package org.moustapha.paygate.provider;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

@AllArgsConstructor
@Service
public class ProviderSimulator {
    private ProviderProperties providerProperties;
    public void call(Provider provider) {
        var random = ThreadLocalRandom.current();
        var latency = providerProperties.getLatency();
        pause(latency + random.nextLong(latency));
        if (random.nextDouble() < failRate(provider)) {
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
