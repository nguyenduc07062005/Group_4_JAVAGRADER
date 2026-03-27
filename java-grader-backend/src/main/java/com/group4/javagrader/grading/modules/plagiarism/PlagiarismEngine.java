package com.group4.javagrader.grading.modules.plagiarism;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PlagiarismEngine {

    private final List<PlagiarismStrategy> strategies;

    public PlagiarismEngine(List<PlagiarismStrategy> strategies) {
        this.strategies = strategies;
    }

    public Map<String, Double> analyze(Path studentSource, List<Path> comparisonSources) {
        Map<String, Double> results = new HashMap<>();
        for (PlagiarismStrategy strategy : strategies) {
            double maxScore = 0.0;
            for (Path comparisonSource : comparisonSources) {
                maxScore = Math.max(maxScore, strategy.compare(studentSource, comparisonSource));
            }
            results.put(strategy.getName(), maxScore);
        }
        return results;
    }
}
