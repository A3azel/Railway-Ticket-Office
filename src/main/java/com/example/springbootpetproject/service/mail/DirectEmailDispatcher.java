package com.example.springbootpetproject.service.mail;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Прежнее поведение: письмо отправляется в фоновом потоке этой же задачи.
 * Если отправка упала или задача остановилась — письмо потеряно, остаётся только строка в логе.
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "app.mail.dispatch", havingValue = "direct", matchIfMissing = true)
public class DirectEmailDispatcher implements EmailDispatcher {

    private final EmailJobProcessor processor;

    public DirectEmailDispatcher(EmailJobProcessor processor) {
        this.processor = processor;
    }

    @Async
    @Override
    public void dispatch(EmailJob job) {
        processor.process(job);
    }
}
