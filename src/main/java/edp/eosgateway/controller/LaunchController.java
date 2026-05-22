package edp.eosgateway.controller;

import edp.eosgateway.config.IntegrationProperties;
import edp.eosgateway.service.EosSsoService;
import edp.eosgateway.service.EosSsoService.LaunchResult;
import edp.eosgateway.service.EosSsoService.SsoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Controller
public class LaunchController {

    private final EosSsoService eosSsoService;
    private final IntegrationProperties integrationProperties;

    public LaunchController(EosSsoService eosSsoService, IntegrationProperties integrationProperties) {
        this.eosSsoService = eosSsoService;
        this.integrationProperties = integrationProperties;
    }

    @GetMapping("/sso/launch")
    public void launch(@RequestParam("token") String token,
                       @RequestParam("app") String app,
                       @RequestParam(value = "redirect", required = false) String redirect,
                       @RequestParam(value = "embedded", defaultValue = "1") String embedded,
                       HttpServletResponse response) throws IOException {
        applyFrameHeaders(response);
        try {
            boolean embeddedFlag = !"0".equals(embedded) && !"false".equalsIgnoreCase(embedded);
            LaunchResult result = eosSsoService.launch(token, app, redirect, embeddedFlag);
            response.sendRedirect(result.getRedirectUrl());
        } catch (SsoException e) {
            writeError(response, e.getMessage());
        } catch (Exception e) {
            writeError(response, "SSO launch failed");
        }
    }

    private void applyFrameHeaders(HttpServletResponse response) {
        if (StringUtils.hasText(integrationProperties.getFrameAncestors())) {
            response.setHeader("Content-Security-Policy",
                    "frame-ancestors " + integrationProperties.getFrameAncestors());
        }
    }

    private void writeError(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        response.setContentType(MediaType.TEXT_HTML_VALUE + ";charset=UTF-8");
        String body = "<!DOCTYPE html><html><head><meta charset=\"UTF-8\"><title>SSO Error</title></head>"
                + "<body><h3>登录失败</h3><p>" + escapeHtml(message) + "</p></body></html>";
        response.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
    }

    private String escapeHtml(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
