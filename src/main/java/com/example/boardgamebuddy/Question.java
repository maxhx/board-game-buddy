package com.example.boardgamebuddy;

public record Question(String gameTitle, String question, String conversationId) {
    public Question {
        if (gameTitle == null || gameTitle.isBlank()) {
            gameTitle = "General Board Game";
        }
    }

    public Question(String gameTitle, String question) {
        this(gameTitle, question, null);
    }

    public Question(String question) {
        this("General Board Game", question, null);
    }
}
