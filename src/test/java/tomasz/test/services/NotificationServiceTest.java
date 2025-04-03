package tomasz.test.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tomasz.test.models.Notification;
import tomasz.test.models.enums.NotificationEvent;
import tomasz.test.models.user.User;
import tomasz.test.repositories.NotificationRepository;
import tomasz.test.services.impl.NotificationServiceImpl;
import tomasz.test.strategies.EmailNotificationStrategy;
import tomasz.test.strategies.InAppNotificationStrategy;
import tomasz.test.strategies.NotificationStrategy;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private EmailNotificationStrategy emailStrategy;

    @Mock
    private InAppNotificationStrategy inAppStrategy;

    private NotificationServiceImpl notificationService;

    private User user;
    private Notification notification;
    private List<Notification> notifications;

    @BeforeEach
    void setUp() {
        notificationService = new NotificationServiceImpl(notificationRepository, emailStrategy, inAppStrategy);

        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");

        notification = Notification.builder()
                .id(1L)
                .recipient(user)
                .message("This is a test notification")
                .type(NotificationEvent.COMMENT_ADDED)
                .read(false)
                .createdAt(LocalDateTime.now())
                .referenceId(100L)
                .build();

        Notification notification2 = Notification.builder()
                .id(2L)
                .recipient(user)
                .message("This is another notification")
                .type(NotificationEvent.POST_LIKED)
                .read(false)
                .createdAt(LocalDateTime.now().minusHours(1))
                .referenceId(101L)
                .build();

        notifications = Arrays.asList(notification, notification2);
    }

    @Test
    void whenSaveNotification_thenReturnSavedNotification() {
        // Arrange
        when(notificationRepository.save(any(Notification.class))).thenReturn(notification);

        // Act
        Notification result = notificationService.save(notification);

        // Assert
        assertNotNull(result);
        assertEquals(notification.getId(), result.getId());
        assertEquals(notification.getMessage(), result.getMessage());
        verify(notificationRepository).save(notification);
    }

    @Test
    void whenUpdateRead_thenMarkNotificationAsRead() {
        // Arrange
        when(notificationRepository.save(any(Notification.class))).thenReturn(notification);

        // Act
        Notification result = notificationService.updateRead(notification);

        // Assert
        assertTrue(result.isRead());
        verify(notificationRepository).save(notification);
    }

    @Test
    void whenFindByRecipient_thenReturnOrderedNotifications() {
        // Arrange
        when(notificationRepository.findByRecipientIdOrderByCreatedAtDesc(1L)).thenReturn(notifications);

        // Act
        List<Notification> result = notificationService.findByRecipientIdOrderByCreatedAtDesc(1L);

        // Assert
        assertEquals(2, result.size());
        assertEquals(notification.getId(), result.get(0).getId());
        verify(notificationRepository).findByRecipientIdOrderByCreatedAtDesc(1L);
    }

    @Test
    void whenSendNotificationWithStrategy_thenUseSpecifiedStrategy() {
        // Arrange
        when(notificationRepository.save(any(Notification.class))).thenReturn(notification);
        doNothing().when(emailStrategy).sendNotification(any(), any());

        // Act
        notificationService.sendNotification(user, notification, "EMAIL");

        // Assert
        verify(notificationRepository).save(notification);
        verify(emailStrategy).sendNotification(user, notification);
        verifyNoInteractions(inAppStrategy);
    }

    @Test
    void whenMarkAllAsRead_thenUpdateAllUnreadNotifications() {
        // Arrange
        doNothing().when(notificationRepository).markAllAsRead(1L);

        // Act
        notificationService.markAllAsRead(1L);

        // Assert
        verify(notificationRepository).markAllAsRead(1L);
    }
}
