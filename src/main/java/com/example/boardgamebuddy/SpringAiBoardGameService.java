package com.example.boardgamebuddy;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@Service("springAiBoardGameService")
public class SpringAiBoardGameService implements BoardGameService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;
    private final ChatMemory chatMemory;

    @Value("classpath:/prompts/system-prompt.st")
    private Resource promptTemplateResource;

    public SpringAiBoardGameService(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {
        this.vectorStore = vectorStore;
        // Chapter 5: In-Memory MessageWindowChatMemory retain last 20 messages
        this.chatMemory = MessageWindowChatMemory.builder()
                .maxMessages(20)
                .build();

        // Register default advisors: MessageChatMemoryAdvisor & QuestionAnswerAdvisor (RAG)
        this.chatClient = chatClientBuilder
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        QuestionAnswerAdvisor.builder(vectorStore).build()
                )
                .build();
    }

    @Override
    public Answer askQuestion(Question question) {
        var answerText = chatClient.prompt()
                .user(question.question())
                .call()
                .content();
        
        return new Answer(question.gameTitle(), answerText, null);
    }

    @Override
    public Answer askQuestionStructured(Question question) {
        return chatClient.prompt()
                .system(systemSpec -> systemSpec
                        .text(promptTemplateResource)
                        .param("gameTitle", question.gameTitle()))
                .user(question.question())
                .call()
                .entity(Answer.class);
    }

    @Override
    public Flux<String> askQuestionStream(Question question) {
        return chatClient.prompt()
                .system(systemSpec -> systemSpec
                        .text(promptTemplateResource)
                        .param("gameTitle", question.gameTitle()))
                .user(question.question())
                .stream()
                .content();
    }

    @Override
    public Answer askQuestionWithRag(Question question) {
        return chatClient.prompt()
                .system(systemSpec -> systemSpec
                        .text(promptTemplateResource)
                        .param("gameTitle", question.gameTitle()))
                .user(question.question())
                .call()
                .entity(Answer.class);
    }

    @Override
    public Answer askQuestionWithMemory(Question question, String conversationId) {
        String activeId = (conversationId != null && !conversationId.isBlank()) 
                ? conversationId 
                : (question.conversationId() != null ? question.conversationId() : "default-conversation");

        return chatClient.prompt()
                .system(systemSpec -> systemSpec
                        .text(promptTemplateResource)
                        .param("gameTitle", question.gameTitle()))
                .user(question.question())
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, activeId))
                .call()
                .entity(Answer.class);
    }

    @Override
    public void loadDocumentToVectorStore(String documentContent, String gameTitle) {
        Document document = new Document(documentContent, Map.of("gameTitle", gameTitle != null ? gameTitle : "General"));
        TokenTextSplitter splitter = TokenTextSplitter.builder().build();
        List<Document> chunks = splitter.apply(List.of(document));
        vectorStore.accept(chunks);
    }
}
