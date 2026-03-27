package com.group4.javagrader.grading.plugins;

public interface LanguagePlugin {

    String getLanguage();

    void compile();

    void run();

    void test();
}
