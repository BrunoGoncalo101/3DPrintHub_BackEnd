package pt.utp.estg.pp.printhub.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final String fromAddress;
    private final String mailUsername;

    public EmailService(ObjectProvider<JavaMailSender> mailSenderProvider,
                        @Value("${app.mail.from:noreply@3dprinthub.pt}") String fromAddress,
                        @Value("${spring.mail.username:}") String mailUsername) {
        this.mailSender = mailSenderProvider.getIfAvailable();
        this.fromAddress = fromAddress;
        this.mailUsername = mailUsername;
    }

    public void sendPasswordResetEmail(String to, String resetLink) {
        if (mailSender == null || mailUsername == null || mailUsername.isBlank()) {
            log.info("[EMAIL SIMULADO] Para: {} | Assunto: Recuperação da palavra-passe | Link: {}", to, resetLink);
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(to);
        message.setSubject("3DPrintHub — Recuperação da palavra-passe");
        message.setText("""
                Olá,

                Recebemos um pedido para redefinir a palavra-passe da tua conta 3DPrintHub.
                Acede ao link abaixo (válido durante 30 minutos) para definir uma nova palavra-passe:

                %s

                Se não foste tu a pedir, podes ignorar este e-mail.
                """.formatted(resetLink));

        mailSender.send(message);
        log.info("E-mail de recuperação enviado com sucesso para {}", to);
    }
}