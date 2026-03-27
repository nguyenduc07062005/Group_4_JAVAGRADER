package com.group4.javagrader.grading.modules.plagiarism;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public class TokenSimilarityStrategy implements PlagiarismStrategy {

    @Override
    public String getName() {
        return "TOKEN";
    }

    @Override
    public double compare(Path studentSource, Path otherSource) {
        try {
            Set<String> left = tokenize(Files.readString(studentSource));
            Set<String> right = tokenize(Files.readString(otherSource));
            if (left.isEmpty() && right.isEmpty()) {
                return 1.0;
            }
            Set<String> intersection = new HashSet<>(left);
            intersection.retainAll(right);
            Set<String> union = new HashSet<>(left);
            union.addAll(right);
            return union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
        } catch (IOException exception) {
            return 0.0;
        }
    }

    private Set<String> tokenize(String content) {
        Set<String> tokens = new HashSet<>();
        for (String token : content.split("[^A-Za-z0-9_]+")) {
            if (!token.isBlank()) {
                tokens.add(token);
            }
        }
        return tokens;
    }
}
