package com.group4.javagrader.grading.modules.scoring;

import java.util.Map;

public class ScoreCalculator {

    public double calculateTenPointScore(Map<String, Double> phaseScores, Map<String, Double> weights) {
        double weightedScore = 0.0;
        for (Map.Entry<String, Double> entry : weights.entrySet()) {
            double phaseScore = phaseScores.getOrDefault(entry.getKey(), 0.0);
            weightedScore += phaseScore * entry.getValue();
        }
        return weightedScore / 10.0;
    }
}
