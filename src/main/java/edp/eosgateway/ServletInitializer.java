package edp.eosgateway;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 * 供外部 Tomcat 等 Servlet 容器以 WAR 方式部署。
 * 使用 {@code mvn -f pom-war.xml clean package} 构建。
 */
public class ServletInitializer extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(EosGatewayApplication.class);
    }
}
