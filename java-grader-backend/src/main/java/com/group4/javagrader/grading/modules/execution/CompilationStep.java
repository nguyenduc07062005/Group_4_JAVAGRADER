package com.group4.javagrader.grading.modules.execution;

import com.group4.javagrader.grading.core.context.GradingContext;
import com.group4.javagrader.grading.core.pipeline.PipelineStep;

import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class CompilationStep implements PipelineStep {

    @Override
    @SuppressWarnings("unchecked")
    public void process(GradingContext context) {
        Path workingDirectory = context.getWorkingDirectory();
        if (workingDirectory == null || !Files.exists(workingDirectory)) {
            context.invalidate("Compilation cannot run without a prepared workspace.");
            return;
        }

        List<Path> sourceFiles = (List<Path>) context.getMetadata().get("sourceFiles");
        if (sourceFiles == null || sourceFiles.isEmpty()) {
            context.invalidate("Compilation cannot run because no Java source files were discovered.");
            return;
        }

        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            context.invalidate("System Java compiler is not available. Run the application with a full JDK.");
            return;
        }

        Path outputDirectory = workingDirectory.resolve(".compiled");
        try {
            Files.createDirectories(outputDirectory);
        } catch (IOException exception) {
            context.invalidate("Failed to create compilation output directory: " + exception.getMessage());
            return;
        }

        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager fileManager = compiler.getStandardFileManager(diagnostics, null, null)) {
            Iterable<? extends JavaFileObject> compilationUnits =
                    fileManager.getJavaFileObjectsFromPaths(sourceFiles);
            List<String> options = new ArrayList<>();
            options.add("-d");
            options.add(outputDirectory.toString());

            boolean success = compiler.getTask(null, fileManager, diagnostics, options, null, compilationUnits).call();
            for (Diagnostic<? extends JavaFileObject> diagnostic : diagnostics.getDiagnostics()) {
                context.log("[COMPILE] " + diagnostic.getKind() + " " + diagnostic.getMessage(null));
            }

            if (!success) {
                context.invalidate("Compilation failed.");
                return;
            }

            context.setCompiledOutputDirectory(outputDirectory);
            context.getMetadata().put("compileSuccess", true);
            context.log("[COMPILE] Compilation succeeded for " + sourceFiles.size() + " source file(s).");
        } catch (IOException exception) {
            context.invalidate("Compilation failed because the file manager could not access source files.");
        }
    }
}
