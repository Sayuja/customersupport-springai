package com.springAI.controller;

import com.springAI.model.ChatMetaData;import com.springAI.model.CustomerQuery;
import com.springAI.service.ChatService;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/ai")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @GetMapping
    public ChatResponse chat(@RequestParam(name = "query") String query) {
        return chatService.getMessage(query);
    }

    @PostMapping
    public ChatResponse chat(@RequestBody CustomerQuery customerQuery) {
        return chatService.chat(customerQuery);
    }

    @PostMapping("/metadata")
    public ChatMetaData chatMetaData(@RequestBody CustomerQuery customerQuery) {
        return chatService.chatMetaData(customerQuery);
    }
}
