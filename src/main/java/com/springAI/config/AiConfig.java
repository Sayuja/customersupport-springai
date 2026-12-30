package com.springAI.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;

@Configuration
public class AiConfig {

    @Bean("groqChatModel")
    public ChatModel groqChatModel(@Value("${GROQ_API_KEY}") String apiKey) {

        OpenAiChatOptions openAiChatOptions = OpenAiChatOptions
                .builder()
                .apiKey(apiKey)
                .baseUrl("https://api.groq.com/openai/v1")
                .model("openai/gpt-oss-120b")
                .temperature(0.9)
                .build();
        return OpenAiChatModel.builder().options(openAiChatOptions).build();
    }

/*    @Bean("groqChatModel2")
    public ChatModel groqChatModel2(@Value("${GROQ_API_KEY2}") String apiKey) {

        OpenAiChatOptions openAiChatOptions = OpenAiChatOptions
                .builder()
                .apiKey(apiKey)
                .baseUrl("https://api.groq.com/openai/v1")
                .model("openai/gpt-oss-120b")
                .temperature(0.9)
                .build();
        return OpenAiChatModel.builder().options(openAiChatOptions).build();
    }*/



    @Bean("groqChatClient")
    public ChatClient groqChatClient(@Qualifier("groqChatModel") ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }

/*    @Bean("groqChatClient2")
    public ChatClient groqChatClient2(@Qualifier("groqChatModel2") ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }*/
}
