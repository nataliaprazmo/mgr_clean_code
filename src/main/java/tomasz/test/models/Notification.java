package tomasz.test.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tomasz.test.models.enums.NotificationEvent;
import tomasz.test.models.user.User;

import java.time.LocalDateTime;

// needed for L4 mediator
@Entity
@Getter
@Setter
@NoArgsConstructor
@Builder
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient;

    @Enumerated(EnumType.STRING)
    private NotificationEvent type;

    @Lob
    @NotBlank(message = "Message cannot be blank.")
    private String message;

    @Builder.Default // Add this annotation to preserve default initialization
    private boolean read = false;

    @Builder.Default // Add this for any other fields with initializers
    private LocalDateTime createdAt = LocalDateTime.now();

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }

    private Long referenceId; // ID of the post/comment this notification refers to

    @Builder
    public Notification(Long id, User recipient, NotificationEvent type, String message, boolean read,
            LocalDateTime createdAt, Long referenceId) {
        this.id = id;
        this.recipient = recipient;
        this.type = type;
        this.message = message;
        this.read = read;
        this.createdAt = createdAt != null ? createdAt : LocalDateTime.now();
        this.referenceId = referenceId;
    }
}
