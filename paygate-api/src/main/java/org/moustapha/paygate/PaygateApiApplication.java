package org.moustapha.paygate;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;


@SpringBootApplication
@ConfigurationPropertiesScan
public class PaygateApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaygateApiApplication.class, args);
    }

}
