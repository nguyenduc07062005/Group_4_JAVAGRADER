package com.group4.javagrader.grading.modules.validation;

import com.group4.javagrader.grading.config.AssignmentConfig;
import com.group4.javagrader.grading.core.context.GradingContext;
import com.group4.javagrader.grading.core.pipeline.PipelineStep;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AssignmentResolverStep implements PipelineStep {

    private static final Pattern ASSIGNMENT_CODE_PATTERN = Pattern.compile("([A-Z]+\\d*)");

    @Override
    public void process(GradingContext context) {
        Path source = context.getInnerZip() != null ? context.getInnerZip() : context.getRawZip();
        if (source == null) {
            context.invalidate("Assignment resolver cannot run without a source ZIP");
            return;
        }

        Matcher matcher = ASSIGNMENT_CODE_PATTERN.matcher(source.getFileName().toString().toUpperCase());
        if (!matcher.find()) {
            context.invalidate("Cannot resolve assignment code from file: " + source.getFileName());
            return;
        }

        AssignmentConfig config = new AssignmentConfig();
        config.setAssignmentCode(matcher.group(1));
        config.setWeights(new HashMap<>(java.util.Map.of(
                "structure", 0.2,
                "naming", 0.1,
                "unitTest", 0.4,
                "output", 0.2,
                "plagiarism", 0.1
        )));

        context.setAssignmentCode(config.getAssignmentCode());
        context.setAssignmentConfig(config);
        context.log("Resolved assignment code: " + config.getAssignmentCode());
    }
}
