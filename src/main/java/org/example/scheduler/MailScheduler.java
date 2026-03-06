package org.example.scheduler;

import org.example.service.MailService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MailScheduler {
    private final MailService mailService;
    public MailScheduler(MailService mailService) {
        this.mailService = mailService;
    }
    @Scheduled(cron = "${app.mail.cron}", zone = "${app.mail.timezone}")
    public void runDailyEmailJob() {
        int count = mailService.sendEmails();
        System.out.println("Scheduled Job: Emails sent = " + count);
    }
}
