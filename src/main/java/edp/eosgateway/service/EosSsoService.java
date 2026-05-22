package edp.eosgateway.service;

import edp.eosgateway.config.IntegrationProperties;
import edp.eosgateway.config.IntegrationProperties.AppConfig;
import edp.eosgateway.dao.EosSsoTokenDao;
import edp.eosgateway.model.EosSsoTokenRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
public class EosSsoService {

    private final EosSsoTokenDao tokenDao;
    private final IntegrationProperties integrationProperties;
    private final RedirectValidator redirectValidator;
    private final SsoTicketService ticketService;

    @Value("${eos.token-max-age-hours:24}")
    private int tokenMaxAgeHours;

    public EosSsoService(EosSsoTokenDao tokenDao,
                         IntegrationProperties integrationProperties,
                         RedirectValidator redirectValidator,
                         SsoTicketService ticketService) {
        this.tokenDao = tokenDao;
        this.integrationProperties = integrationProperties;
        this.redirectValidator = redirectValidator;
        this.ticketService = ticketService;
    }

    public LaunchResult launch(String eosToken, String appCode, String redirectParam, boolean embedded) {
        if (!StringUtils.hasText(eosToken)) {
            throw new SsoException("EOS token is required");
        }
        if (!StringUtils.hasText(appCode)) {
            throw new SsoException("App code is required");
        }

        AppConfig app = integrationProperties.getApps().get(appCode);
        if (app == null || !app.isEnabled()) {
            throw new SsoException("Application not registered or disabled: " + appCode);
        }

        EosSsoTokenRecord record = tokenDao.findByToken(eosToken.trim());
        if (record == null) {
            throw new SsoException("Invalid or expired EOS token");
        }

        validateTokenAge(record);
        validateResource(record, app);

        String normalizedInput = redirectValidator.normalizeRedirectInput(redirectParam, app);
        String gotoPath = redirectValidator.resolveRedirect(normalizedInput, app);

        String ticket = ticketService.issueTicket(record.getUsername(), appCode, gotoPath);

        LaunchResult result = new LaunchResult();
        result.setRedirectUrl(buildTargetUrl(app, ticket, gotoPath, embedded));
        result.setUsername(record.getUsername());
        result.setGotoPath(gotoPath);
        return result;
    }

    private void validateTokenAge(EosSsoTokenRecord record) {
        if (tokenMaxAgeHours <= 0) {
            return;
        }
        Date ref = record.getLastUpdate() != null ? record.getLastUpdate() : record.getLoginDate();
        if (ref == null) {
            return;
        }
        long maxAge = TimeUnit.HOURS.toMillis(tokenMaxAgeHours);
        if (System.currentTimeMillis() - ref.getTime() > maxAge) {
            throw new SsoException("EOS token expired");
        }
    }

    private void validateResource(EosSsoTokenRecord record, AppConfig app) {
        if (!StringUtils.hasText(app.getResource())) {
            return;
        }
        String expected = app.getResource().trim();
        String actual = record.getResource() == null ? "" : record.getResource().trim();
        if (!expected.equalsIgnoreCase(actual)) {
            throw new SsoException("Token resource mismatch");
        }
    }

    private String buildTargetUrl(AppConfig app, String ticket, String gotoPath, boolean embedded) {
        String base = app.getBaseUrl();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        StringBuilder url = new StringBuilder(base).append("/?ssoTicket=").append(urlEncode(ticket));
        if (app.isEmbeddedParam() && embedded) {
            url.append("&embedded=1");
        }
        url.append("&goto=").append(urlEncode(gotoPath));
        return url.toString();
    }

    private String urlEncode(String value) {
        try {
            return java.net.URLEncoder.encode(value, "UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            return value;
        }
    }

    @lombok.Data
    public static class LaunchResult {
        private String redirectUrl;
        private String username;
        private String gotoPath;
    }

    public static class SsoException extends RuntimeException {
        public SsoException(String message) {
            super(message);
        }
    }
}
