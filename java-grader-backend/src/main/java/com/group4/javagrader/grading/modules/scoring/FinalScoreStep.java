package com.group4.javagrader.grading.modules.scoring;

import com.group4.javagrader.grading.config.AssignmentConfig;
import com.group4.javagrader.grading.core.context.GradingContext;
import com.group4.javagrader.grading.core.pipeline.PipelineStep;

public class FinalScoreStep implements PipelineStep {

    private final ScoreCalculator scoreCalculator;

    public FinalScoreStep(ScoreCalculator scoreCalculator) {
        this.scoreCalculator = scoreCalculator;
    }

    @Override
    public void process(GradingContext context) {
        AssignmentConfig assignmentConfig = context.getAssignmentConfig();
        if (assignmentConfig == null) {
            context.invalidate("Final score cannot be calculated without assignment configuration.");
            return;
        }

        double finalScore = scoreCalculator.calculateTenPointScore(
                context.getPhaseScores(),
                assignmentConfig.getWeights()
        );
        context.getMetadata().put("finalScore", Math.round(finalScore * 10.0d) / 10.0d);
        context.log("[SCORE] Final ten-point score = " + context.getMetadata().get("finalScore"));
    }
}
