package com.springAI.service;

import com.openai.errors.OpenAIIoException;
import com.openai.errors.OpenAIServiceException;
import com.openai.errors.RateLimitException;
import com.springAI.model.AIProvider;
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
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.core.io.Resource;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;

import java.util.Map;
import java.util.Objects;

@Service
@Slf4j
public class ChatService {


    ChatClient groqChatClient;

    ChatClient groqChatClient2;

    @Value("classpath:/prompts/systemPrompt.st")
    private Resource resource;

    ChatService(@Qualifier("groqChatClient") ChatClient groqChatClient, @Qualifier("groqChatClient2") ChatClient groqChatClient2) {
        this.groqChatClient = groqChatClient;
        this.groqChatClient2 = groqChatClient2;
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

            assert chatResponse != null;
            Usage usage = chatResponse.getMetadata().getUsage();
            return ChatMetaData.builder()
                    .reply(Objects.requireNonNull(chatResponse.getResult()).getOutput().getText())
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

    public String getMessage(String query, String modelType) {
        try {
            return Objects.requireNonNull(Objects.requireNonNull(getGroqChatClient(modelType)
                    .prompt()
                    .system(s -> s.text(String.valueOf(resource)))
                    .user(query)
                    .call()
                    .chatResponse()).getResult()).getOutput().getText();
        } catch (RateLimitException ex) {
            log.warn("LLM rate limit hit");
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Too many requests, please try again shortly", ex);

        } catch (OpenAIServiceException ex) {
            log.error("LLM call failed, status {}", ex.statusCode());

            HttpStatus status = ex.statusCode() >= 500
                    ? HttpStatus.SERVICE_UNAVAILABLE
                    : HttpStatus.INTERNAL_SERVER_ERROR;

            throw new ResponseStatusException(
                    status, "AI service is temporarily unavailable", ex);

        } catch (OpenAIIoException ex) {
            log.error("LLM timeout or network problem");
            throw new ResponseStatusException(
                    HttpStatus.GATEWAY_TIMEOUT,
                    "AI service took too long", ex);
        }
    }


    private ChatClient getGroqChatClient(String modelType) {
        if ("Primary".equalsIgnoreCase(modelType)) {
            return groqChatClient;
        } else return groqChatClient2;
    }

    public String chatDynamicModel(CustomerQuery query) {
        SystemPromptTemplate systemPromptTemplate = new SystemPromptTemplate(resource);
        Prompt systemPrompt = systemPromptTemplate.create(
                Map.of("customerName", query.getCustomerName(),
                        "tone", query.getTone()));
        try {
            return ask(query, systemPrompt, AIProvider.GROQ1);
        } catch (ResponseStatusException ex) {
            if (ex.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS || ex.getStatusCode() == HttpStatus.GATEWAY_TIMEOUT || ex.getStatusCode() == HttpStatus.INTERNAL_SERVER_ERROR) {
                log.warn("Groq1 failed, using Groq2");
                return ask(query, systemPrompt, AIProvider.GROQ2);
            } else {
                throw ex;
            }
        }
    }

    private String ask(CustomerQuery query, Prompt systemPrompt, AIProvider aiProvider) {
        try {
            ChatClient chatClient = aiProvider == AIProvider.GROQ1 ? groqChatClient : groqChatClient2;
            return Objects.requireNonNull(Objects.requireNonNull(chatClient
                    .prompt()
                    .system(systemPrompt.getContents())
                    .user(query.getComplaint())
                    .call()
                    .chatResponse()).getResult()).getOutput().getText();
        } catch (RateLimitException ex) {
            log.warn("LLM rate limit hit");
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Too many requests, please try again shortly", ex);

        } catch (OpenAIServiceException ex) {
            log.error("LLM call failed, status {}", ex.statusCode());

            HttpStatus status = ex.statusCode() >= 500
                    ? HttpStatus.SERVICE_UNAVAILABLE
                    : HttpStatus.INTERNAL_SERVER_ERROR;

            throw new ResponseStatusException(
                    status, "AI service is temporarily unavailable", ex);

        } catch (OpenAIIoException ex) {
            log.error("LLM timeout or network problem");
            throw new ResponseStatusException(
                    HttpStatus.GATEWAY_TIMEOUT,
                    "AI service took too long", ex);
        }
    }
}