package com.example.springbootpetproject.service.mail;

/**
 * Задание на отправку письма — то, что кладётся в очередь SQS как JSON.
 * <p>
 * PDF билета в сообщение не кладём (лимит размера сообщения, лишний трафик): передаём
 * только ключ объекта в хранилище билетов, обработчик сам загружает файл. Это паттерн
 * claim check — «в очереди квиток, сам груз лежит на складе».
 *
 * @param ticketKey ключ PDF в TicketStorage; null для письма без вложения
 * @param fileName  имя вложения; null для письма без вложения
 */
public record EmailJob(String to, String subject, String text, String ticketKey, String fileName) {

    public static EmailJob text(String to, String subject, String text) {
        return new EmailJob(to, subject, text, null, null);
    }

    public static EmailJob withTicket(String to, String subject, String text, String ticketKey, String fileName) {
        return new EmailJob(to, subject, text, ticketKey, fileName);
    }

    public boolean hasTicket() {
        return ticketKey != null;
    }
}
