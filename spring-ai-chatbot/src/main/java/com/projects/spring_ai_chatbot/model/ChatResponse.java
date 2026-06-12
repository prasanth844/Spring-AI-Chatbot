package com.projects.spring_ai_chatbot.model;

public record ChatResponse(
        String sessionId,
        String message,
        String role
) {};
