package com.example.springbootpetproject.service.mail;

import com.example.springbootpetproject.service.anotherServices.MailService;
import com.example.springbootpetproject.service.storage.TicketStorage;
import org.springframework.stereotype.Component;

/** Выполняет задание: при необходимости загружает PDF из хранилища и отправляет письмо. */
@Component
public class EmailJobProcessor {

    private final MailService mailService;
    private final TicketStorage ticketStorage;

    public EmailJobProcessor(MailService mailService, TicketStorage ticketStorage) {
        this.mailService = mailService;
        this.ticketStorage = ticketStorage;
    }

    /** Синхронно: исключение означает, что письмо не отправлено. */
    public void process(EmailJob job) {
        if (job.hasTicket()) {
            byte[] pdf = ticketStorage.load(job.ticketKey());
            mailService.sendMessageWithAttachment(job.to(), job.subject(), job.text(), pdf, job.fileName());
        } else {
            mailService.sendSimpleMessage(job.to(), job.subject(), job.text());
        }
    }
}
