package org.moustapha.paygate.provider;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import java.util.concurrent.ThreadLocalRandom;

@AllArgsConstructor
@Service
@Slf4j
public class ProviderSimulator {
    private ProviderProperties providerProperties;
    public void call(Provider provider, String transactionId) {
        var random = ThreadLocalRandom.current();
        var latency = providerProperties.getLatency();
        pause(latency + random.nextLong(latency));
        log.atDebug()
                .addKeyValue("transaction", transactionId)
                .addKeyValue("latency_ms", latency)
                .addKeyValue("provider", provider)
                .log("Simulation de l'appel au provider");
        log.debug("Appel su fournisseur {} (latence simule {} transaction {})",
                provider,
                latency,
                transactionId);
        if (random.nextDouble() < failRate(provider)) {
            log.atDebug()
                    .addKeyValue("transactionId", transactionId)
                    .addKeyValue("latency_ms", latency)
                    .addKeyValue("provider", provider)
                    .log("Echec de l'appel au provider");
            log.warn("Fournisseur {} en echec apres {} ms (transaction {} )",
                    provider,
                    latency,
                    transactionId);
            throw new ProviderException(
               random.nextDouble() < 0.7 ?"provider_timeout failed": "provider_declined");

        }

    }

    private double failRate(Provider provider) {
        return switch (provider) {
            case AIRTEL_MONEY -> providerProperties.getAirtelMoney().getFailRate();
            case MY_NITA -> providerProperties.getMyNita().getFailRate();
            case AMANATA -> providerProperties.getAmanata().getFailRate();
            case VISA -> providerProperties.getVisa().getFailRate();
        };
    }

    private void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
