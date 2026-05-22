package edp.eosgateway.model;

import lombok.Data;

import java.util.Date;

@Data
public class EosSsoTokenRecord {
    private String username;
    private String token;
    private Date loginDate;
    private Date lastUpdate;
    private String resource;
    private String userTitle;
    private String ip;
}
