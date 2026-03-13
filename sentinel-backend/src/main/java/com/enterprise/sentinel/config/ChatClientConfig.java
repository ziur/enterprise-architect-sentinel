package com.enterprise.sentinel.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for Spring AI ChatClient.
 */
@Configuration
public class ChatClientConfig {

    /**
     * Creates a ChatClient bean using the auto-configured ChatModel
     * (Anthropic Claude via spring-ai-anthropic-spring-boot-starter).
     */
    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .build();
    }
}
