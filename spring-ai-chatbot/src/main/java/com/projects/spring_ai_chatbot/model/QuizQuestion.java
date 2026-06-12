package com.projects.spring_ai_chatbot.model;

import java.util.Map;

public record QuizQuestion(
        String question,
        Map<String ,String> options,
        String correctAnswer,
        String explanation
) {};
