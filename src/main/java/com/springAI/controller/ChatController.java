package com.springAI.controller;

import com.springAI.model.ChatMetaData;
import com.springAI.model.CustomerQuery;
import com.springAI.service.ChatService;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;


@RestController
@RequestMapping("/api/v1")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @GetMapping()
    public ChatResponse chat(@RequestBody CustomerQuery customerQuery) {
        return chatService.chat(customerQuery);
    }

    @GetMapping("/support/reply")
    public ChatMetaData chatMetaData(@RequestBody CustomerQuery customerQuery) {
        return chatService.chatMetaData(customerQuery);
    }

    @GetMapping(value = "/support/reply/stream",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public Flux<String> chatStream(@RequestBody CustomerQuery customerQuery) {
        return chatService.chatFlux(customerQuery.getComplaint());
    }

    @GetMapping("/support/reply/multimodel")
    public String multiModelChat(@RequestParam(name = "query") String customerQuery, @RequestParam(name = "modelType") String modelType) {
        return chatService.getMessage(customerQuery, modelType);
    }

    @GetMapping("/support/reply/dynamicmodel")
    public String dynamicMultiModelChat(@RequestBody CustomerQuery customerQuery) {
        return chatService.chatDynamicModel(customerQuery);
    }

}
