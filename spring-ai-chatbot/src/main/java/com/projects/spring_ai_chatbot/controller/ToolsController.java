package com.projects.spring_ai_chatbot.controller;

import com.projects.spring_ai_chatbot.model.CodeReview;
import com.projects.spring_ai_chatbot.model.QuizQuestion;
import com.projects.spring_ai_chatbot.service.ToolsService;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tools")
public class ToolsController {

    private final ToolsService toolsService;

    public ToolsController(ToolsService toolsService){
        this.toolsService = toolsService;
    }

    @GetMapping("/quiz")
    public QuizQuestion generateQuiz(@RequestParam String topic,
                                     @RequestParam(defaultValue = "medium") String difficulty){
        return toolsService.generateQuiz(topic,difficulty);
    }

    @PostMapping("/review")
    public CodeReview codeReview(@RequestBody String code){
        return toolsService.codeReview(code);
    }
}
