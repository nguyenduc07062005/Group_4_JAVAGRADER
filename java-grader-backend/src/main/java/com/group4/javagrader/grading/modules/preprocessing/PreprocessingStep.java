package com.group4.javagrader.grading.modules.preprocessing;

import com.group4.javagrader.grading.core.context.GradingContext;
import com.group4.javagrader.grading.core.pipeline.PipelineStep;

import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PreprocessingStep implements PipelineStep {

    private static final Pattern STUDENT_ID_PATTERN = Pattern.compile("(\\d{8,})");

    @Override
    public void process(GradingContext context) {
        Path rawZip = context.getRawZip();
        if (rawZip == null) {
            context.invalidate("Missing raw ZIP input");
            return;
        }

        String fileName = rawZip.getFileName().toString();
        if (!fileName.endsWith(".zip")) {
            context.invalidate("Invalid input format: " + fileName);
            return;
        }

        Matcher matcher = STUDENT_ID_PATTERN.matcher(fileName);
        if (!matcher.find()) {
            context.invalidate("Cannot extract student ID from file name: " + fileName);
            return;
        }

        context.setStudentId(matcher.group(1));
        context.log("Detected student ID: " + context.getStudentId());
    }
}
