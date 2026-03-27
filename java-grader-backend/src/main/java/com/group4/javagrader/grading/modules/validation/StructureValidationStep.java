package com.group4.javagrader.grading.modules.validation;

import com.group4.javagrader.grading.config.AssignmentConfig;
import com.group4.javagrader.grading.core.context.GradingContext;
import com.group4.javagrader.grading.core.pipeline.PipelineStep;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class StructureValidationStep implements PipelineStep {

    @Override
    public void process(GradingContext context) {
        AssignmentConfig config = context.getAssignmentConfig();
        Path workingDirectory = context.getWorkingDirectory();
        if (config == null) {
            context.invalidate("Missing assignment config for structure validation");
            return;
        }
        if (workingDirectory == null || !Files.exists(workingDirectory)) {
            context.log("Working directory not prepared yet. Structure validation deferred.");
            return;
        }

        for (String requiredFile : config.getRequiredFiles()) {
            if (!containsRequiredFile(workingDirectory, requiredFile)) {
                context.invalidate("Missing required file: " + requiredFile);
                return;
            }
        }

        context.getPhaseScores().put("structure", 100.0);
        context.log("Structure validation passed");
    }

    private boolean containsRequiredFile(Path workingDirectory, String requiredFile) {
        if (requiredFile == null || requiredFile.isBlank()) {
            return true;
        }

        Path directCandidate = workingDirectory.resolve(requiredFile);
        if (Files.exists(directCandidate)) {
            return true;
        }

        Path requiredPath = Path.of(requiredFile);
        String requiredName = requiredPath.getFileName().toString();
        try (var walk = Files.walk(workingDirectory)) {
            return walk.filter(Files::isRegularFile)
                    .anyMatch(path -> path.getFileName().toString().equals(requiredName)
                            || workingDirectory.relativize(path).toString().replace('\\', '/')
                            .endsWith(requiredFile.replace('\\', '/')));
        } catch (IOException exception) {
            return false;
        }
    }
}
