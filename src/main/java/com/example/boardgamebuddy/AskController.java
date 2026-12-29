package com.example.boardgamebuddy;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
public class AskController {

    private final BoardGameService boardGameService;

    public AskController(BoardGameService boardGameService) {
        this.boardGameService = boardGameService;
    }

    @PostMapping(path = "/ask", produces = MediaType.APPLICATION_JSON_VALUE)
    public Answer ask(@RequestBody Question question) {
        return boardGameService.askQuestion(question);
    }

    @PostMapping(path = "/ask/structured", produces = MediaType.APPLICATION_JSON_VALUE)
    public Answer askStructured(@RequestBody Question question) {
        return boardGameService.askQuestionStructured(question);
    }

    @PostMapping(path = "/ask/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> askStream(@RequestBody Question question) {
        return boardGameService.askQuestionStream(question);
    }

    @PostMapping(path = "/ask/rag", produces = MediaType.APPLICATION_JSON_VALUE)
    public Answer askRag(@RequestBody Question question) {
        return boardGameService.askQuestionWithRag(question);
    }

    @PostMapping(path = "/ask/chat", produces = MediaType.APPLICATION_JSON_VALUE)
    public Answer askChat(
            @RequestBody Question question,
            @RequestHeader(name = "X-Conversation-Id", required = false) String headerConversationId) {
        String activeConvId = (headerConversationId != null && !headerConversationId.isBlank()) 
                ? headerConversationId 
                : (question.conversationId() != null ? question.conversationId() : "default-conversation");
        return boardGameService.askQuestionWithMemory(question, activeConvId);
    }

    @PostMapping(path = "/documents/load", consumes = MediaType.TEXT_PLAIN_VALUE)
    public String loadDocument(
            @RequestBody String documentContent,
            @RequestParam(name = "gameTitle", defaultValue = "General") String gameTitle) {
        boardGameService.loadDocumentToVectorStore(documentContent, gameTitle);
        return "Successfully indexed document chunks to Qdrant vector store for game: " + gameTitle;
    }
}
