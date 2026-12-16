package org.tidepool.keycloak.extensions.broker;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Some Epic instances return client-specific endpoints and issuer from
 * {@code .well-known/smart-configuration} only when the {@code Epic-Client-ID} header is sent.
 */
class SMARTIdentityProviderDiscoveryHeadersTest {

    private static final String CLIENT_ID = "tidepool";

    @Test
    void sendsNoHeaderByDefault() {
        SMARTIdentityProviderConfig config = new SMARTIdentityProviderConfig();
        config.setClientId(CLIENT_ID);

        assertThat(config.isSendEpicClientIdHeader()).isFalse();
        assertThat(config.getDiscoveryHeaders()).isEmpty();
    }

    @Test
    void sendsClientIdWhenEnabled() {
        SMARTIdentityProviderConfig config = config(CLIENT_ID, "true");

        assertThat(config.getDiscoveryHeaders())
                .containsExactly(Map.entry("Epic-Client-ID", CLIENT_ID));
    }

    @Test
    void acceptsCaseInsensitiveTrue() {
        assertThat(config(CLIENT_ID, "TRUE").getDiscoveryHeaders())
                .containsExactly(Map.entry("Epic-Client-ID", CLIENT_ID));
    }

    @Test
    void sendsNoHeaderWhenDisabled() {
        assertThat(config(CLIENT_ID, "false").getDiscoveryHeaders()).isEmpty();
    }

    @Test
    void sendsNoHeaderWhenClientIdIsMissingOrBlank() {
        assertThat(config(null, "true").getDiscoveryHeaders()).isEmpty();
        assertThat(config(" ", "true").getDiscoveryHeaders()).isEmpty();
    }

    @Test
    void trimsClientId() {
        assertThat(config(" " + CLIENT_ID + " ", "true").getDiscoveryHeaders())
                .containsExactly(Map.entry("Epic-Client-ID", CLIENT_ID));
    }

    @Test
    void doesNotChangeMaskedSecretReuse() {
        SMARTIdentityProviderConfig stored = config(CLIENT_ID, "false");
        stored.setIssuer("https://fhir.example-ehr.org/r4");
        SMARTIdentityProviderConfig update = config(CLIENT_ID, "true");
        update.setIssuer("https://fhir.example-ehr.org/r4");

        assertThat(update.canReuseMaskedClientSecret(stored)).isTrue();
    }

    private static SMARTIdentityProviderConfig config(String clientId, String sendEpicClientIdHeader) {
        SMARTIdentityProviderConfig config = new SMARTIdentityProviderConfig();
        config.setClientId(clientId);
        config.getConfig().put(SMARTIdentityProviderConfig.SEND_EPIC_CLIENT_ID_HEADER, sendEpicClientIdHeader);
        return config;
    }
}
