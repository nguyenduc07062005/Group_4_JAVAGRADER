package com.group4.javagrader.grading.modules.plagiarism;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public class TextSimilarityStrategy implements PlagiarismStrategy {

    @Override
    public String getName() {
        return "TEXT";
    }

    @Override
    public double compare(Path studentSource, Path otherSource) {
        try {
            Set<String> left = new HashSet<>(Files.readAllLines(studentSource));
            Set<String> right = new HashSet<>(Files.readAllLines(otherSource));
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
}
