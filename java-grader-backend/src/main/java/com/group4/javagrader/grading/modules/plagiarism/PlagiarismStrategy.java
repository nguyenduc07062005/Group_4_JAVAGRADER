package com.group4.javagrader.grading.modules.plagiarism;

import java.nio.file.Path;

public interface PlagiarismStrategy {

    String getName();

    double compare(Path studentSource, Path otherSource);
}
