package com.group4.javagrader.grading.core.pipeline;

import com.group4.javagrader.grading.core.context.GradingContext;

import java.util.ArrayList;
import java.util.List;

public class GradingPipeline {

    private final List<PipelineStep> steps = new ArrayList<>();

    public GradingPipeline addStep(PipelineStep step) {
        steps.add(step);
        return this;
    }

    public void execute(GradingContext context) {
        for (PipelineStep step : steps) {
            context.log("[PIPELINE] START " + step.getName());
            step.process(context);
            context.log("[PIPELINE] END " + step.getName());
            if (!context.isValid()) {
                context.log("[PIPELINE] STOP due to invalid context");
                return;
            }
        }
    }

    public List<PipelineStep> getSteps() {
        return steps;
    }
}
