package tomasz.test.config;

import org.springframework.context.annotation.Configuration;
import javax.annotation.PreDestroy;
import tomasz.test.loggers.DatabaseLogger;

@Configuration
public class DatabaseConfig {

    @PreDestroy
    public void cleanup() {
        DatabaseLogger.getInstance().close();
    }
}