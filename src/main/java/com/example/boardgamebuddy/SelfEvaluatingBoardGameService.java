package com.example.boardgamebuddy;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.evaluation.RelevancyEvaluator;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service("selfEvaluatingBoardGameService")
@Primary
public class SelfEvaluatingBoardGameService implements BoardGameService {

    private final BoardGameService delegate;
    private final RelevancyEvaluator evaluator;

    public SelfEvaluatingBoardGameService(
            @Qualifier("springAiBoardGameService") BoardGameService delegate,
            ChatClient.Builder chatClientBuilder) {
        this.delegate = delegate;
        this.evaluator = new RelevancyEvaluator(chatClientBuilder);
    }

    @Override
    @Retryable(retryFor = AnswerNotRelevantException.class, maxAttempts = 3)
    public Answer askQuestion(Question question) {
        Answer answer = delegate.askQuestion(question);
        evaluateRelevancy(question, answer.answer());
        return answer;
    }

    @Override
    public Answer askQuestionStructured(Question question) {
        return delegate.askQuestionStructured(question);
    }

    @Override
    public Flux<String> askQuestionStream(Question question) {
        return delegate.askQuestionStream(question);
    }

    @Override
    public Answer askQuestionWithRag(Question question) {
        return delegate.askQuestionWithRag(question);
    }

    @Override
    public Answer askQuestionWithMemory(Question question, String conversationId) {
        return delegate.askQuestionWithMemory(question, conversationId);
    }

    @Override
    public void loadDocumentToVectorStore(String documentContent, String gameTitle) {
        delegate.loadDocumentToVectorStore(documentContent, gameTitle);
    }

    @Recover
    public Answer recover(AnswerNotRelevantException e, Question question) {
        return new Answer(question.gameTitle(), "I'm sorry, I wasn't able to generate a relevant answer.", "Failed relevancy evaluation after max attempts.");
    }

    private void evaluateRelevancy(Question question, String answerText) {
        var evalRequest = new EvaluationRequest(question.question(), answerText);
        var evalResponse = evaluator.evaluate(evalRequest);
        if (!evalResponse.isPass()) {
            throw new AnswerNotRelevantException(question.question(), answerText);
        }
    }
}
