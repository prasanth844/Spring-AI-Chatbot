package com.projects.spring_ai_chatbot.controller;

import com.projects.spring_ai_chatbot.model.ChatRequest;
import org.springframework.ai.chat.messages.Message;
import com.projects.spring_ai_chatbot.model.ChatResponse;
import com.projects.spring_ai_chatbot.service.ChatService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService){
        this.chatService = chatService;
    }

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request){
        return chatService.chat(request.sessionId(),request.message());
    }

    @PostMapping(value = "/stream",produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> StreamChat(@RequestBody ChatRequest request){
        return chatService.streamChat(request.sessionId(),request.message());
    }

    @GetMapping("/history")
    public List<Message> getHistory(@RequestParam String sessionId){
        return chatService.getHistory(sessionId);
    }

    @DeleteMapping("/reset")
    public String reset(@RequestParam String sessionId){
        chatService.clearHistory(sessionId);
        return "Conversation reset for session "+sessionId;
    }
}
