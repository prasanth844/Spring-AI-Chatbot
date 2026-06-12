package com.projects.spring_ai_chatbot.service;

import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import com.projects.spring_ai_chatbot.model.ChatResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;

    public ChatService(ChatMemory chatMemory,ChatClient.Builder builder){
        this.chatMemory = chatMemory;
        this.chatClient = builder
                .defaultSystem("""
                        You are a smart ,friendly AI assistant.
                        You remember everything said in this conversation.
                        Always use the user's name if they've shared it.
                        Be concise, helpful and conversational.
                        If you don't know something say so honestly.
                        """)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();
    }

    public ChatResponse chat(String sessionId, String message) {
        String response = chatClient
                .prompt()
                .user(message)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID,sessionId))
                .call()
                .content();
        return new ChatResponse(sessionId, response, "assistant");
    }

    public Flux<String> streamChat(String sessionId, String message){
        return chatClient
                .prompt()
                .user(message)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID,sessionId))
                .stream()
                .content();
    }

    public List<Message> getHistory(String sessionId){
        return chatMemory.get(sessionId);
    }
    public void clearHistory(String sessionId){
         chatMemory.clear(sessionId);
    }
}
