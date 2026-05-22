package edp.eosgateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Data
@ConfigurationProperties(prefix = "integration")
public class IntegrationProperties {

    private String ticketSecret = "change-me-eos-ticket-secret";
    private int ticketTtlSeconds = 120;
    private String frameAncestors = "";
    private Map<String, AppConfig> apps = new LinkedHashMap<>();

    @Data
    public static class AppConfig {
        private boolean enabled = true;
        private String baseUrl;
        private String resource = "";
        private String defaultRedirect = "/#/projects";
        private boolean embeddedParam = true;
        private List<String> allowedRedirects;
    }
}
