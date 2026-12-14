package org.moustapha.paygate.provider;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;


@Setter
@Getter
@ConfigurationProperties(prefix = "provider")
public class ProviderProperties {
    private long latency;
    private Settings airtelMoney= new Settings();
    private Settings myNita= new Settings();
    private Settings amanata= new Settings();
    private Settings visa= new Settings();

    @Getter
    @Setter
    public static class Settings{
        private double failRate;
    }
}
