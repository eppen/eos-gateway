package edp.eosgateway.config;

import com.alibaba.druid.pool.DruidDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
public class EosDataSourceConfig {

    @Value("${eos.datasource.url}")
    private String url;

    @Value("${eos.datasource.username}")
    private String username;

    @Value("${eos.datasource.password:}")
    private String password;

    @Value("${eos.datasource.driver-class-name}")
    private String driverClassName;

    @Bean
    public DataSource eosDataSource() {
        DruidDataSource ds = new DruidDataSource();
        ds.setUrl(url);
        ds.setUsername(username);
        ds.setPassword(password);
        ds.setDriverClassName(driverClassName);
        ds.setInitialSize(1);
        ds.setMinIdle(1);
        ds.setMaxActive(5);
        ds.setValidationQuery("select 1");
        ds.setTestWhileIdle(true);
        return ds;
    }

    @Bean
    public JdbcTemplate eosJdbcTemplate(DataSource eosDataSource) {
        return new JdbcTemplate(eosDataSource);
    }
}
