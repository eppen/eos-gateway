package edp.eosgateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

import edp.eosgateway.config.IntegrationProperties;

@SpringBootApplication
@EnableConfigurationProperties(IntegrationProperties.class)
public class EosGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(EosGatewayApplication.class, args);
    }
}
