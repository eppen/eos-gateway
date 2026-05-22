package edp.eosgateway.service;

import edp.eosgateway.config.IntegrationProperties.AppConfig;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.util.List;

@Component
public class RedirectValidator {

    public String resolveRedirect(String redirectParam, AppConfig app) {
        String redirect = normalize(redirectParam);
        if (!StringUtils.hasText(redirect)) {
            redirect = normalize(app.getDefaultRedirect());
        }
        if (!StringUtils.hasText(redirect)) {
            redirect = "/#/projects";
        }
        validatePath(redirect, app.getAllowedRedirects());
        return redirect;
    }

    /**
     * Accept relative path or full URL whose host matches app base-url.
     */
    public String normalizeRedirectInput(String input, AppConfig app) {
        if (!StringUtils.hasText(input)) {
            return null;
        }
        String trimmed = input.trim();
        if (trimmed.contains("://")) {
            try {
                URI uri = URI.create(trimmed);
                URI base = URI.create(trimmedBase(app.getBaseUrl()));
                if (uri.getHost() == null || !uri.getHost().equalsIgnoreCase(base.getHost())) {
                    throw new IllegalArgumentException("Redirect host not allowed");
                }
                String path = uri.getRawPath() == null ? "" : uri.getRawPath();
                String query = uri.getRawQuery();
                String fragment = uri.getRawFragment();
                StringBuilder sb = new StringBuilder(path);
                if (StringUtils.hasText(query)) {
                    sb.append('?').append(query);
                }
                if (StringUtils.hasText(fragment)) {
                    sb.append('#').append(fragment);
                }
                return normalize(sb.toString());
            } catch (IllegalArgumentException e) {
                throw e;
            } catch (Exception e) {
                throw new IllegalArgumentException("Invalid redirect URL");
            }
        }
        return normalize(trimmed);
    }

    private String trimmedBase(String baseUrl) {
        if (!StringUtils.hasText(baseUrl)) {
            throw new IllegalArgumentException("App base-url not configured");
        }
        return baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    private String normalize(String path) {
        if (!path.startsWith("/")) {
            path = "/" + path;
        }
        if (path.startsWith("//")) {
            throw new IllegalArgumentException("Invalid redirect path");
        }
        return path;
    }

    private void validatePath(String redirect, List<String> allowed) {
        if (allowed == null || allowed.isEmpty()) {
            return;
        }
        for (String pattern : allowed) {
            if (redirect.equals(pattern) || redirect.startsWith(pattern)) {
                return;
            }
        }
        throw new IllegalArgumentException("Redirect path not allowed: " + redirect);
    }
}
