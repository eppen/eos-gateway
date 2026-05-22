package edp.eosgateway.dao;

import edp.eosgateway.model.EosSsoTokenRecord;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

@Repository
public class EosSsoTokenDao {

    private static final String SELECT_BY_TOKEN =
            "SELECT TOP 1 Username, Token, LoginDate, LastUpdate, Resource, UserTitle, IP "
                    + "FROM dbo.eos_sso_publictoken WHERE Token = ?";

    private final JdbcTemplate jdbcTemplate;

    public EosSsoTokenDao(JdbcTemplate eosJdbcTemplate) {
        this.jdbcTemplate = eosJdbcTemplate;
    }

    public EosSsoTokenRecord findByToken(String token) {
        List<EosSsoTokenRecord> list = jdbcTemplate.query(SELECT_BY_TOKEN, ROW_MAPPER, token);
        return list.isEmpty() ? null : list.get(0);
    }

    private static final RowMapper<EosSsoTokenRecord> ROW_MAPPER = new RowMapper<EosSsoTokenRecord>() {
        @Override
        public EosSsoTokenRecord mapRow(ResultSet rs, int rowNum) throws SQLException {
            EosSsoTokenRecord r = new EosSsoTokenRecord();
            r.setUsername(rs.getString("Username"));
            r.setToken(rs.getString("Token"));
            r.setLoginDate(toDate(rs.getTimestamp("LoginDate")));
            r.setLastUpdate(toDate(rs.getTimestamp("LastUpdate")));
            r.setResource(rs.getString("Resource"));
            r.setUserTitle(rs.getString("UserTitle"));
            r.setIp(rs.getString("IP"));
            return r;
        }

        private Date toDate(Timestamp ts) {
            return ts == null ? null : new Date(ts.getTime());
        }
    };
}
