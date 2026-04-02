package com.csye6225.reactive_web_service.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class SnsPublisherService {

    private final SnsClient snsClient;
    private final String snsTopicArn;
    private final ObjectMapper objectMapper;

    public SnsPublisherService(SnsClient snsClient, @Value("${aws.sns.topic-arn:}") String snsTopicArn) {
        this.snsClient = snsClient;
        this.snsTopicArn = snsTopicArn;
        this.objectMapper = new ObjectMapper();
    }

    public void publishEmailVerification(String email, UUID token) {
        try {
            log.debug("Publishing email verification to SNS for email: {}", email);

            if (snsTopicArn == null || snsTopicArn.isEmpty()) {
                log.warn("SNS_TOPIC_ARN environment variable not set. Skipping SNS publish.");
                return;
            }

            // Create JSON message with email and token
            Map<String, String> message = new HashMap<>();
            message.put("email", email);
            message.put("token", token.toString());

            String jsonMessage = objectMapper.writeValueAsString(message);

            PublishRequest publishRequest = PublishRequest.builder()
                    .topicArn(snsTopicArn)
                    .message(jsonMessage)
                    .subject("Email Verification Required")
                    .build();

            log.info("Sending SNS publish request for email: {}", email);
            PublishResponse result = snsClient.publish(publishRequest);
            log.info("Email verification message published successfully to SNS. Message ID: {}", result.messageId());
        } catch (Exception e) {
            log.error("Failed to publish email verification to SNS for email: {}", email, e);
            throw new RuntimeException("Failed to publish to SNS", e);
        }
    }
}
