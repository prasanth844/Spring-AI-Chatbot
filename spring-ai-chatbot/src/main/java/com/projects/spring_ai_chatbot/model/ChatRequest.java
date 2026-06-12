package com.projects.spring_ai_chatbot.model;

public record ChatRequest (
    String sessionId,
    String message
){};
