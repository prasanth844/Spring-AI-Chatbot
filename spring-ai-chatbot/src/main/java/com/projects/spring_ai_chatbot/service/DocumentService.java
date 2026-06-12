package com.projects.spring_ai_chatbot.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;


import org.springframework.ai.document.Document;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class DocumentService {
    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    public DocumentService(VectorStore vectorStore,ChatClient.Builder builder){
        this.vectorStore = vectorStore;
        this.chatClient = builder
                .defaultSystem("""
                        You are a document assistant.
                        If the answer is not in the context, say:
                        "I couldn't find that in the document."
                        Answer questions strictly from the provided context.
                        Never use outside knowledge to fill gaps.
                        """)
                .build();
    }

    public int ingestText(String content) {
        Document document = new Document(content);
        TokenTextSplitter splitter = new TokenTextSplitter();
        List<Document> chunks = splitter.apply(List.of(document));
        vectorStore.add(chunks);
        return chunks.size();
    }

    public int ingestFile(MultipartFile file) throws IOException{
        Resource resource = new ByteArrayResource(file.getBytes()){
            @Override
            public String getFilename(){
                return file.getOriginalFilename();
            }
        };
        List<Document> documents;
        String filename = file.getOriginalFilename().toLowerCase();
        if(filename.endsWith(".pdf")){
            documents = new PagePdfDocumentReader(resource).get();
        }else{
            documents = new TikaDocumentReader(resource).get();
        }
        TokenTextSplitter splitter = new TokenTextSplitter();
        List<Document> chunks = splitter.apply(documents);
        vectorStore.add(chunks);
        return chunks.size();
    }

    public String askDocument(String question){
        List<Document> chunks = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(3)
                        .similarityThreshold(0.5)
                        .build()
        );
        if(chunks.isEmpty()){
            return "No relevant information found. Please upload a document first";
        }
        String context = chunks.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n---\n\n"));
        String prompt = """
                Context:
                {context}
                Question : {question}
                
                Answer strictly from the context above:
                """
                .replace("{context}", context)
                .replace("{question}", question);
        return chatClient
                .prompt()
                .user(prompt)
                .call()
                .content();
    }
}
