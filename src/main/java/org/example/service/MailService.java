package org.example.service;

import org.example.model.Contact;
import org.example.repository.ContactRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
@Service
public class MailService {

    private final ContactRepository repository;
    private final SmtpMailSender smtpMailSender;

    @Value("${app.daily-limit}")
    private int dailyLimit;

    @Value("${app.delay-ms}")
    private int delayMs;

    @Value("${spring.datasource.name}")
    private String tableName;

    public MailService(ContactRepository repository,
                       SmtpMailSender smtpMailSender) {
        this.repository = repository;
        this.smtpMailSender = smtpMailSender;
    }
    public int sendEmails() {

        List<Contact> contacts = repository.findUnsent(dailyLimit);

        int sentCount = 0;

        for (Contact contact : contacts) {
            try {

                //Send email first
                smtpMailSender.send(
                        contact.getFirstName(),
                        contact.getEmail()
                );

                //Mark as sent ONLY if successful
                repository.markAsSent(contact.getId());

                sentCount++;
                System.out.println(contact.getFirstName() + " sent " + contact.getEmail());

                Thread.sleep(delayMs);

            } catch (Exception e) {
                System.out.println("Failed to send to: " + contact.getEmail());
                e.printStackTrace();
            }
        }

        return sentCount;
    }
}