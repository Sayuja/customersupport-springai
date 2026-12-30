package com.springAI.service;

import com.springAI.model.ChatMetaData;
import com.springAI.model.CustomerQuery;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.core.io.Resource;
import reactor.core.publisher.Flux;

import java.util.Map;

@Service
@Slf4j
public class ChatService {


    ChatClient groqChatClient;

    @Value("classpath:/prompts/systemPrompt.st")
    private Resource resource;

    ChatService(@Qualifier("groqChatClient") ChatClient groqChatClient) {
        this.groqChatClient = groqChatClient;
    }

    public ChatResponse getMessage(String query) {

        try {
            return groqChatClient
                    .prompt()
                    .system(s -> s.text(String.valueOf(resource)))
                    .user(query)
                    .call()
                    .chatResponse();
        } catch (Exception e) {
            log.error(e.getMessage());
            throw e;
        }
    }

    public ChatResponse chat(CustomerQuery query) {
        //Prompt systemPrompt = new Prompt(new SystemMessage(String.valueOf(resource)));
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(resource);
        Prompt systemPrompt = systemPromptTemplate.create(
                Map.of("customerName", query.getCustomerName(),
                        "tone", query.getTone()));
        try {
            return groqChatClient
                    .prompt()
                    .system(systemPrompt.getContents())
                    .user(query.getComplaint())
                    .call()
                    .chatResponse();
        } catch (Exception e) {
            log.error(e.getMessage());
            throw e;
        }
    }

    public ChatMetaData chatMetaData(CustomerQuery query) {
        //Prompt systemPrompt = new Prompt(new SystemMessage(String.valueOf(resource)));
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(resource);
        Prompt systemPrompt = systemPromptTemplate.create(
                Map.of("customerName", query.getCustomerName(),
                        "tone", query.getTone()));
        try {
            ChatResponse chatResponse = groqChatClient
                    .prompt()
                    .system(systemPrompt.getContents())
                    .user(query.getComplaint())
                    .call()
                    .chatResponse();

            Usage usage = chatResponse.getMetadata().getUsage();
            return ChatMetaData.builder()
                    .reply(chatResponse.getResult().getOutput().getText())
                    .model(chatResponse.getMetadata().getModel())
                    .finishReason(chatResponse.getResult().getMetadata().getFinishReason())
                    .inputTokens(usage.getPromptTokens())
                    .outputTokens(usage.getCompletionTokens()).build();


        } catch (Exception e) {
            log.error(e.getMessage());
            throw e;
        }
    }

    public Flux<String> chatFlux(String query) {

        try {
            return groqChatClient
                    .prompt()
                    .system(s -> s.text(String.valueOf(resource)))
                    .user(query)
                    .stream()
                    .content();
        } catch (Exception e) {
            log.error(e.getMessage());
            throw e;
        }
    }
}