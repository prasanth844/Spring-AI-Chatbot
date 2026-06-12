package com.projects.spring_ai_chatbot.model;

import java.util.List;

public record CodeReview(
        String overallRating,
        List<String> strengths,
        List<String> issues,
        List<String> suggestions,
        String summary
) {};
