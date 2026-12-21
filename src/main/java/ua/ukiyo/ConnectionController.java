package ua.ukiyo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ConnectionController {
    private static final Logger log = LoggerFactory.getLogger(ConnectionController.class);
    private final JdbcTemplate jdbc;

    public ConnectionController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    
    @GetMapping("/api/check")
    public ResponseEntity<String> checkDatabase() {
        try {
            Integer result = jdbc.queryForObject("SELECT 1", Integer.class);
            if (Integer.valueOf(1).equals(result)) {
                return ResponseEntity.ok("MySQL connected");
            }
        } catch (DataAccessException e) {
            Throwable cause = e.getMostSpecificCause();

            if (cause instanceof java.sql.SQLException sqlException) {
                log.warn("MySQL check failed. Exception type: {}, SQL state: {}, error code: {}",
                        cause.getClass().getSimpleName(),
                        sqlException.getSQLState(),
                        sqlException.getErrorCode());
            } else {
                log.warn("MySQL check failed. Exception type: {}",
                        cause.getClass().getSimpleName());
            }
        }
        return ResponseEntity.status(503).body("MySQL unavailable");
    }
}
