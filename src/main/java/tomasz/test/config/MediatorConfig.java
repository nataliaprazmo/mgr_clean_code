package tomasz.test.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tomasz.test.mediator.NotificationMediator;
import tomasz.test.mediator.NotificationMediatorImpl;
import tomasz.test.services.NotificationService;

// needed for L4 mediator
@Configuration
public class MediatorConfig {
    @Bean
    public NotificationMediator notificationMediator(NotificationService notificationService) {
        return new NotificationMediatorImpl(notificationService);
    }
}
