package com.example.springbootpetproject.service.mail;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.Message;

/**
 * Обработчик очереди писем: один фоновый поток в каждой задаче ECS.
 * <ul>
 *   <li>long polling (waitTimeSeconds=20): запрос ждёт сообщения до 20 с, а не крутится впустую —
 *       меньше пустых запросов и денег;</li>
 *   <li>сообщение удаляется только ПОСЛЕ успешной отправки. При ошибке оно не удаляется и
 *       станет снова видимым через visibility timeout очереди — повтор;</li>
 *   <li>после maxReceiveCount неудач SQS сам переносит сообщение в dead-letter queue.</li>
 * </ul>
 * SQS Standard доставляет «хотя бы один раз», поэтому в редких случаях письмо может
 * прийти дважды — для писем это допустимо; для денег понадобилась бы идемпотентность.
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "app.mail.dispatch", havingValue = "sqs")
public class SqsEmailWorker implements SmartLifecycle {

    private final SqsClient sqs;
    private final ObjectMapper objectMapper;
    private final EmailJobProcessor processor;
    private final String queueUrl;

    private volatile boolean running;
    private Thread thread;

    public SqsEmailWorker(SqsClient sqs, ObjectMapper objectMapper, EmailJobProcessor processor,
                          @Value("${app.mail.sqs.queue-url}") String queueUrl) {
        this.sqs = sqs;
        this.objectMapper = objectMapper;
        this.processor = processor;
        this.queueUrl = queueUrl;
    }

    @Override
    public void start() {
        running = true;
        thread = new Thread(this::pollLoop, "sqs-email-worker");
        thread.setDaemon(true);
        thread.start();
        log.info("SQS email worker started for {}", queueUrl);
    }

    @Override
    public void stop() {
        running = false;
        if (thread != null) {
            thread.interrupt();
        }
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    private void pollLoop() {
        while (running) {
            try {
                var messages = sqs.receiveMessage(r -> r.queueUrl(queueUrl)
                        .maxNumberOfMessages(10)
                        .waitTimeSeconds(20)
                        .messageSystemAttributeNamesWithStrings("ApproximateReceiveCount")).messages();
                messages.forEach(this::handle);
            } catch (Exception e) {
                if (!running) {
                    return;
                }
                log.error("cannot receive from SQS, retry in 5s", e);
                sleepQuietly();
            }
        }
    }

    private void handle(Message message) {
        String attempt = message.attributesAsStrings().getOrDefault("ApproximateReceiveCount", "?");
        try {
            EmailJob job = objectMapper.readValue(message.body(), EmailJob.class);
            processor.process(job);
            sqs.deleteMessage(r -> r.queueUrl(queueUrl).receiptHandle(message.receiptHandle()));
            log.info("email job {} done (attempt {})", message.messageId(), attempt);
        } catch (Exception e) {
            // Не удаляем: сообщение вернётся в очередь после visibility timeout
            log.error("email job {} failed (attempt {}), will be retried", message.messageId(), attempt, e);
        }
    }

    private void sleepQuietly() {
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
