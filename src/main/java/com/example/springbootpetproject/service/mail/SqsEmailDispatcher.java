package com.example.springbootpetproject.service.mail;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;

/**
 * Кладёт задание в очередь SQS и сразу возвращает управление. Письмо отправит
 * {@link SqsEmailWorker}; если отправка упадёт, сообщение вернётся в очередь и будет
 * повторено, а после нескольких неудач уйдёт в dead-letter queue — письмо не теряется.
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "app.mail.dispatch", havingValue = "sqs")
public class SqsEmailDispatcher implements EmailDispatcher {

    private final SqsClient sqs;
    private final ObjectMapper objectMapper;
    private final String queueUrl;

    public SqsEmailDispatcher(SqsClient sqs, ObjectMapper objectMapper,
                              @Value("${app.mail.sqs.queue-url}") String queueUrl) {
        this.sqs = sqs;
        this.objectMapper = objectMapper;
        this.queueUrl = queueUrl;
    }

    @Override
    public void dispatch(EmailJob job) {
        try {
            String body = objectMapper.writeValueAsString(job);
            var response = sqs.sendMessage(r -> r.queueUrl(queueUrl).messageBody(body));
            log.info("email job queued, messageId={}", response.messageId());
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("cannot serialize email job", e);
        }
    }
}
