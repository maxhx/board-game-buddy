package com.example.boardgamebuddy;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.evaluation.FactCheckingEvaluator;
import org.springframework.ai.chat.evaluation.RelevancyEvaluator;
import org.springframework.ai.document.Document;
import org.springframework.ai.evaluation.EvaluationRequest;
import org.springframework.ai.evaluation.EvaluationResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class SpringAiBoardGameServiceTests {

    @Autowired
    @Qualifier("springAiBoardGameService")
    private BoardGameService boardGameService;

    @Autowired
    private ChatClient.Builder chatClientBuilder;

    private RelevancyEvaluator relevancyEvaluator;
    private FactCheckingEvaluator factCheckingEvaluator;

    @BeforeEach
    public void setup() {
        this.relevancyEvaluator = new RelevancyEvaluator(chatClientBuilder);
        this.factCheckingEvaluator = new FactCheckingEvaluator(chatClientBuilder);
    }

    @Test
    public void evaluateRelevancy() {
        String userText = "How many victory points are needed to win Catan?";
        Question question = new Question("Catan", userText);
        Answer answer = boardGameService.askQuestion(question);

        EvaluationRequest evaluationRequest = new EvaluationRequest(userText, answer.answer());
        EvaluationResponse response = relevancyEvaluator.evaluate(evaluationRequest);

        Assertions.assertThat(response.isPass())
                .withFailMessage("The answer '%s' is not relevant to question '%s'", answer.answer(), userText)
                .isTrue();
    }

    @Test
    public void evaluateFactualAccuracy() {
        String userText = "In Catan, how many victory points do you need to win?";
        Question question = new Question("Catan", userText);
        Answer answer = boardGameService.askQuestion(question);

        var officialRules = List.of(new Document(
                "Official Catan rules: a player wins immediately upon reaching 10 victory points on their turn."));
        EvaluationRequest evaluationRequest = new EvaluationRequest(userText, officialRules, answer.answer());
        EvaluationResponse response = factCheckingEvaluator.evaluate(evaluationRequest);

        Assertions.assertThat(response.isPass())
                .withFailMessage("The answer '%s' is not factually accurate for question '%s'", answer.answer(), userText)
                .isTrue();
    }
}
