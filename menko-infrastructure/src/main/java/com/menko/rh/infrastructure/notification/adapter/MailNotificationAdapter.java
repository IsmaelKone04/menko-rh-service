package com.menko.rh.infrastructure.notification.adapter;

import com.menko.rh.domain.port.out.NotificationPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class MailNotificationAdapter implements NotificationPort {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:no-reply@menko-rh.com}")
    private String fromEmail;

    @Async
    @Override
    public void sendPasswordResetEmail(String toEmail, String fullName, String resetLink) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("[Menko RH] Réinitialisation de votre mot de passe");
        message.setText(String.format("""
                Bonjour %s,

                Vous avez demandé la réinitialisation de votre mot de passe.

                Cliquez sur le lien suivant pour réinitialiser votre mot de passe (valide 60 minutes) :
                %s

                Si vous n'avez pas fait cette demande, ignorez cet email.

                L'équipe Menko RH
                """, fullName, resetLink));
        try {
            mailSender.send(message);
            log.info("Email de réinitialisation envoyé à {}", toEmail);
        } catch (Exception e) {
            log.error("Erreur envoi email réinitialisation à {} : {}", toEmail, e.getMessage());
        }
    }

    @Async
    @Override
    public void sendWelcomeEmail(String toEmail, String fullName, String temporaryPassword) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("[Menko RH] Bienvenue ! Votre compte a été créé");
        message.setText(String.format("""
                Bonjour %s,

                Votre compte sur la plateforme Menko RH a été créé.

                Email : %s
                Mot de passe temporaire : %s

                Veuillez changer votre mot de passe lors de votre première connexion.

                L'équipe Menko RH
                """, fullName, toEmail, temporaryPassword));
        try {
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Erreur envoi email bienvenue à {} : {}", toEmail, e.getMessage());
        }
    }

    @Async
    @Override
    public void sendAccountLockedEmail(String toEmail, String fullName, LocalDateTime lockedUntil) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("[Menko RH] Votre compte a été verrouillé");
        message.setText(String.format("""
                Bonjour %s,

                Votre compte a été temporairement verrouillé suite à plusieurs tentatives de connexion échouées.

                Il sera automatiquement déverrouillé à : %s

                Si ce n'est pas vous, contactez immédiatement votre administrateur RH.

                L'équipe Menko RH
                """, fullName, lockedUntil));
        try {
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Erreur envoi email verrouillage à {} : {}", toEmail, e.getMessage());
        }
    }
}
