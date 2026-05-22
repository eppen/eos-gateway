package edp.eosgateway.service;

import edp.eosgateway.config.IntegrationProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.UUID;

@Service
public class SsoTicketService {

    private static final String CLAIM_APP = "app";
    private static final String CLAIM_GOTO = "goto";
    private static final String CLAIM_USERNAME = "username";

    private final IntegrationProperties properties;

    public SsoTicketService(IntegrationProperties properties) {
        this.properties = properties;
    }

    public String issueTicket(String username, String app, String gotoPath) {
        long now = System.currentTimeMillis();
        Date exp = new Date(now + properties.getTicketTtlSeconds() * 1000L);
        return Jwts.builder()
                .setId(UUID.randomUUID().toString())
                .claim(CLAIM_USERNAME, username)
                .claim(CLAIM_APP, app)
                .claim(CLAIM_GOTO, gotoPath)
                .setExpiration(exp)
                .signWith(SignatureAlgorithm.HS512, properties.getTicketSecret())
                .compact();
    }

    public TicketClaims parseTicket(String ticket) {
        Claims claims = Jwts.parser()
                .setSigningKey(properties.getTicketSecret())
                .parseClaimsJws(ticket)
                .getBody();
        TicketClaims tc = new TicketClaims();
        tc.setUsername(claims.get(CLAIM_USERNAME, String.class));
        tc.setApp(claims.get(CLAIM_APP, String.class));
        tc.setGotoPath(claims.get(CLAIM_GOTO, String.class));
        return tc;
    }

    @lombok.Data
    public static class TicketClaims {
        private String username;
        private String app;
        private String gotoPath;
    }
}
