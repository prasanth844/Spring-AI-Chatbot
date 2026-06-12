package com.projects.spring_ai_chatbot.service;

import com.projects.spring_ai_chatbot.model.CodeReview;
import com.projects.spring_ai_chatbot.model.QuizQuestion;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Service;

@Service
public class ToolsService {

    private final ChatClient chatClient;

    public ToolsService(ChatClient.Builder builder){
        this.chatClient = builder.build();
    }

    public QuizQuestion generateQuiz(String topic, String difficulty){
        BeanOutputConverter<QuizQuestion> converter = new BeanOutputConverter<>(QuizQuestion.class);
        String prompt = """
                Generate a {difficulty} multiple choice quiz question about {topic}.
                Provide exactly 4 options labeled A, B, C, D.
                {format}
                """
                .replace("{topic}", topic)
                .replace("{difficulty}", difficulty)
                .replace("{format}", converter.getFormat());
        return converter.convert(
                chatClient
                .prompt()
                .user(prompt)
                .call()
                .content());
    }

    public CodeReview codeReview(String code){
        BeanOutputConverter<CodeReview> converter = new BeanOutputConverter<>(CodeReview.class);
        String prompt = """
                Review the following Java code as a senior developer.
                Be specific, constructive and concise.
                
                ```java
                {code}
                ```
                {format}
                """
                .replace("{code}", code)
                .replace("{format}",converter.getFormat());
        return converter.convert(
                chatClient
                        .prompt()
                        .user(prompt)
                        .call()
                        .content()
        );
    }
}
