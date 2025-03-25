package tomasz.test.config;

import org.springframework.context.annotation.Configuration;
import tomasz.test.loggers.DatabaseLogger;

import javax.annotation.PreDestroy;

@Configuration
public class DatabaseConfig {

    @PreDestroy
    public void cleanup() {
        DatabaseLogger.getInstance().close();
    }
}