package com.example.boardgamebuddy;

import reactor.core.publisher.Flux;

public interface BoardGameService {
    Answer askQuestion(Question question);
    Answer askQuestionStructured(Question question);
    Flux<String> askQuestionStream(Question question);
    Answer askQuestionWithRag(Question question);
    Answer askQuestionWithMemory(Question question, String conversationId);
    void loadDocumentToVectorStore(String documentContent, String gameTitle);
}
