package com.group4.javagrader.grading.core.pipeline;

import com.group4.javagrader.grading.core.context.GradingContext;

public interface PipelineStep {

    default String getName() {
        return getClass().getSimpleName();
    }

    void process(GradingContext context);
}
