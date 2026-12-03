package com.example.springbootpetproject.service.mail;

/**
 * Как приложение передаёт письмо на отправку: сразу в фоновом потоке (direct)
 * или через очередь Amazon SQS (sqs). Выбор — свойство app.mail.dispatch.
 */
public interface EmailDispatcher {

    void dispatch(EmailJob job);
}
