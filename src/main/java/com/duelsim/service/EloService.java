package com.duelsim.service;

public interface EloService {

    double expectedScore(int playerRating, int opponentRating);

    int ratingChange(int playerRating, int opponentRating, double actualScore);

    boolean determineWinner(int player1Rating, int player2Rating);
}
