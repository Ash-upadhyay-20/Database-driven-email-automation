package org.example.service;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.util.Properties;

@Component
public class SmtpMailSender {

    @Value("${mail.username}")
    private String username;

    @Value("${mail.app-password}")
    private String appPassword;

    @Value("${mail.subject}")
    private String subject;

    @Value("${mail.attachment}")
    private String attachmentPath;

    public void send(String name, String email) throws Exception {

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.ssl.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "465");

        Session session = Session.getInstance(props,
                new Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(username, appPassword);
                    }
                });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(username));
        message.setRecipients(Message.RecipientType.TO,
                InternetAddress.parse(email));
        message.setSubject(subject);

        MimeBodyPart textPart = new MimeBodyPart();
        textPart.setText(
                "Hi " + name + ",\n\n" +
                        "I hope you're doing well.\n\n" +
                        "I am a recent graduate with hands-on experience in Java, Spring Boot, SQL, and REST APIs.\n" +
                        "I am actively seeking a fresher opportunity.\n\n" +
                        "Please find my resume attached.\n\n" +
                        "Best Regards,\nAshish Upadhyay"
        );

        MimeBodyPart attachmentPart = new MimeBodyPart();
        attachmentPart.attachFile(new File(attachmentPath));

        Multipart multipart = new MimeMultipart();
        multipart.addBodyPart(textPart);
        multipart.addBodyPart(attachmentPart);

        message.setContent(multipart);

        Transport.send(message);
    }
}