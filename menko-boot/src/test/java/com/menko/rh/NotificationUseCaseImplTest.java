package com.menko.rh;

import com.menko.rh.application.usecase.NotificationUseCaseImpl;
import com.menko.rh.domain.exception.NotificationNotFoundException;
import com.menko.rh.domain.model.Notification;
import com.menko.rh.domain.port.in.NotificationUseCase;
import com.menko.rh.domain.port.out.NotificationRepository;
import com.menko.rh.domain.valueobject.PagedResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitaires — NotificationUseCaseImpl")
class NotificationUseCaseImplTest {

    @Mock private NotificationRepository notificationRepository;

    private NotificationUseCaseImpl useCase;

    private final UUID notificationId = UUID.randomUUID();
    private final UUID recipientId = UUID.randomUUID();
    private final UUID filialeId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        useCase = new NotificationUseCaseImpl(notificationRepository);
    }

    @Test
    @DisplayName("createNotification — crée une notification non lue")
    void createNotification_createsUnreadNotification() {
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Notification result = useCase.createNotification(buildCreateCommand());

        assertThat(result.getRecipientId()).isEqualTo(recipientId);
        assertThat(result.getTitle()).isEqualTo("Congé approuvé");
        assertThat(result.isRead()).isFalse();
        assertThat(result.getReadAt()).isNull();
    }

    @Test
    @DisplayName("markAsRead — marque la notification comme lue")
    void markAsRead_marksNotificationAsRead() {
        Notification unread = buildNotification(false);
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.of(unread));
        when(notificationRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Notification result = useCase.markAsRead(notificationId, recipientId);

        assertThat(result.isRead()).isTrue();
        assertThat(result.getReadAt()).isNotNull();
    }

    @Test
    @DisplayName("markAsRead — retourne la notification sans la sauvegarder si déjà lue")
    void markAsRead_skipsSaveWhenAlreadyRead() {
        Notification alreadyRead = buildNotification(true);
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.of(alreadyRead));

        Notification result = useCase.markAsRead(notificationId, recipientId);

        assertThat(result.isRead()).isTrue();
        verify(notificationRepository, never()).save(any());
    }

    @Test
    @DisplayName("markAsRead — lève NotificationNotFoundException si introuvable ou pas propriétaire")
    void markAsRead_throwsWhenNotFoundOrWrongRecipient() {
        Notification otherUserNotification = buildNotification(false).toBuilder()
                .recipientId(UUID.randomUUID())
                .build();
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.of(otherUserNotification));

        assertThatThrownBy(() -> useCase.markAsRead(notificationId, recipientId))
                .isInstanceOf(NotificationNotFoundException.class);
    }

    @Test
    @DisplayName("markAllAsRead — délègue au repository")
    void markAllAsRead_delegatesToRepository() {
        useCase.markAllAsRead(recipientId);
        verify(notificationRepository).markAllAsRead(recipientId);
    }

    @Test
    @DisplayName("listByUser — délègue au repository avec flag unreadOnly")
    void listByUser_delegatesToRepository() {
        when(notificationRepository.findByRecipient(eq(recipientId), eq(true), anyInt(), anyInt()))
                .thenReturn(new PagedResult<>(List.of(), 0, 0, 0, 20));

        PagedResult<Notification> result = useCase.listByUser(recipientId, true, 0, 20);

        assertThat(result.content()).isEmpty();
        verify(notificationRepository).findByRecipient(recipientId, true, 0, 20);
    }

    @Test
    @DisplayName("countUnread — délègue au repository")
    void countUnread_delegatesToRepository() {
        when(notificationRepository.countUnread(recipientId)).thenReturn(5L);

        long count = useCase.countUnread(recipientId);

        assertThat(count).isEqualTo(5L);
    }

    @Test
    @DisplayName("deleteNotification — lève NotificationNotFoundException si pas propriétaire")
    void deleteNotification_throwsWhenNotOwner() {
        Notification otherUser = buildNotification(false).toBuilder()
                .recipientId(UUID.randomUUID())
                .build();
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.of(otherUser));

        assertThatThrownBy(() -> useCase.deleteNotification(notificationId, recipientId))
                .isInstanceOf(NotificationNotFoundException.class);

        verify(notificationRepository, never()).delete(any());
    }

    @Test
    @DisplayName("deleteNotification — supprime si propriétaire")
    void deleteNotification_deletesWhenOwner() {
        Notification notification = buildNotification(false);
        when(notificationRepository.findById(notificationId)).thenReturn(Optional.of(notification));

        useCase.deleteNotification(notificationId, recipientId);

        verify(notificationRepository).delete(notificationId);
    }

    // ---- Helpers ----

    private NotificationUseCase.CreateNotificationCommand buildCreateCommand() {
        return new NotificationUseCase.CreateNotificationCommand(
                recipientId, filialeId, "LEAVE_APPROVED",
                "Congé approuvé", "Votre demande de congé a été approuvée.",
                "LEAVE_REQUEST", UUID.randomUUID());
    }

    private Notification buildNotification(boolean read) {
        return Notification.builder()
                .id(notificationId)
                .recipientId(recipientId)
                .filialeId(filialeId)
                .type("LEAVE_APPROVED")
                .title("Congé approuvé")
                .body("Votre demande de congé a été approuvée.")
                .read(read)
                .readAt(read ? Instant.now() : null)
                .createdAt(Instant.now())
                .build();
    }
}
