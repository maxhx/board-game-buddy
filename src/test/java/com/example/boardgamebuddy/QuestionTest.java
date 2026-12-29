package com.example.boardgamebuddy;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class QuestionTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void usesDefaultGameTitleWhenRequestOmitsIt() throws Exception {
        Question question = objectMapper.readValue("""
                {"question":"How many victory points are needed to win Catan?"}
                """, Question.class);

        assertThat(question.gameTitle()).isEqualTo("General Board Game");
        assertThat(question.question()).isEqualTo("How many victory points are needed to win Catan?");
    }
}
