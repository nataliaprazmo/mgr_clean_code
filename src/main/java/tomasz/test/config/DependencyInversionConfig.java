package tomasz.test.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import tomasz.test.loggers.DatabaseLoggerSystem;
import tomasz.test.loggers.LoggingSystem;
import tomasz.test.models.post.Post;
import tomasz.test.notification.EmailNotificationProvider;
import tomasz.test.notification.InAppNotificationProvider;
import tomasz.test.notification.NotificationProvider;
import tomasz.test.services.PostBackupService;
import tomasz.test.services.impl.EnhancedPostBackupServiceImpl;
import tomasz.test.storage.InMemoryStorageService;
import tomasz.test.storage.StorageService;

import java.util.List;

//t8 zasady2 - Konfiguracja Spring dla DIP
/**
 * Konfiguracja zależności dla Spring z wykorzystaniem DIP
 */
@Configuration
public class DependencyInversionConfig {

  // usage t8 zasady2 - Dostarczanie konkretnych implementacji do wstrzyknięcia
  // jako abstrakcje
  @Bean
  @Primary
  public LoggingSystem loggingSystem() {
    return DatabaseLoggerSystem.getInstance();
  }

  @Bean
  public List<NotificationProvider> notificationProviders(
      EmailNotificationProvider emailProvider,
      InAppNotificationProvider inAppProvider) {
    return List.of(emailProvider, inAppProvider);
  }

  @Bean
  @Primary
  public StorageService<Long, Post> postStorageService() {
    return new InMemoryStorageService<>();
  }

  @Bean
  @Primary
  public PostBackupService enhancedPostBackupService(StorageService<Long, Post> storageService) {
    return new EnhancedPostBackupServiceImpl(storageService);
  }
  // end t8 zasady2
}
// end t8 zasady2
