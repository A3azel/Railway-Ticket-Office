package com.example.springbootpetproject.configurtion;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;

/** Клиент Amazon SQS. Креды — default credentials chain (в ECS это task role). */
@Configuration
@ConditionalOnProperty(name = "app.mail.dispatch", havingValue = "sqs")
public class SqsConfig {

    @Bean(destroyMethod = "close")
    public SqsClient sqsClient(@Value("${app.mail.sqs.region}") String region) {
        return SqsClient.builder().region(Region.of(region)).build();
    }
}
