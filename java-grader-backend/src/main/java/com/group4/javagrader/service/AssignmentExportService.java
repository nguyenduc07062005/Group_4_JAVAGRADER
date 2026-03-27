package com.group4.javagrader.service;

import com.group4.javagrader.dto.GeneratedExportDto;
import com.group4.javagrader.entity.Assignment;
import com.group4.javagrader.entity.PlagiarismFlag;
import com.group4.javagrader.entity.Submission;
import com.group4.javagrader.exception.ResourceNotFoundException;
import com.group4.javagrader.repository.AssignmentRepository;
import com.group4.javagrader.repository.PlagiarismFlagRepository;
import com.group4.javagrader.repository.SubmissionRepository;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FontUnderline;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class AssignmentExportService {

    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final PlagiarismFlagRepository plagiarismFlagRepository;
    private final Path exportsRoot;

    public AssignmentExportService(AssignmentRepository assignmentRepository,
                                   SubmissionRepository submissionRepository,
                                   PlagiarismFlagRepository plagiarismFlagRepository,
                                   @Value("${app.storage.exports-dir}") String exportsDir) {
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.plagiarismFlagRepository = plagiarismFlagRepository;
        this.exportsRoot = Paths.get(exportsDir).toAbsolutePath().normalize();
    }

    public List<GeneratedExportDto> generateExports(Long assignmentId) {
        Assignment assignment = getAssignment(assignmentId);
        List<Submission> submissions = submissionRepository.findByAssignmentId(assignmentId);
        List<PlagiarismFlag> flags = plagiarismFlagRepository.findByAssignmentId(assignmentId);
        Path assignmentDir = resolveAssignmentDir(assignment);

        try {
            Files.createDirectories(assignmentDir);
            writeGradebookCsv(assignmentDir, assignment, submissions);
            writeGradebookXlsx(assignmentDir, assignment, submissions);
            writeValidationCsv(assignmentDir, submissions);
            writeValidationXlsx(assignmentDir, submissions);
            writePlagiarismCsv(assignmentDir, flags);
            writePlagiarismXlsx(assignmentDir, flags);
            writeBatchAudit(assignmentDir, assignment, submissions, flags);
            writeBatchAuditPdf(assignmentDir, assignment, submissions, flags);
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to generate export files.", ex);
        }

        return listGeneratedExports(assignmentId);
    }

    public List<GeneratedExportDto> listGeneratedExports(Long assignmentId) {
        Assignment assignment = getAssignment(assignmentId);
        Path assignmentDir = resolveAssignmentDir(assignment);
        if (!Files.exists(assignmentDir)) {
            return List.of();
        }

        try (var files = Files.list(assignmentDir)) {
            return files
                    .filter(Files::isRegularFile)
                    .sorted(Comparator.comparing(this::lastModified).reversed())
                    .map(path -> toDto(assignmentId, path))
                    .toList();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read generated export files.", ex);
        }
    }

    public Path resolveGeneratedExport(Long assignmentId, String fileName) {
        Assignment assignment = getAssignment(assignmentId);
        Path assignmentDir = resolveAssignmentDir(assignment);
        Path resolved = assignmentDir.resolve(Paths.get(fileName).getFileName().toString()).normalize();
        if (!resolved.startsWith(assignmentDir) || !Files.exists(resolved) || !Files.isRegularFile(resolved)) {
            throw new ResourceNotFoundException("Export file not found");
        }
        return resolved;
    }

    private GeneratedExportDto toDto(Long assignmentId, Path path) {
        try {
            String fileName = path.getFileName().toString();
            return new GeneratedExportDto(
                    fileName,
                    describeFile(fileName),
                    formatOf(fileName),
                    Files.size(path),
                    lastModified(path),
                    "/api/assignments/" + assignmentId + "/exports/download?fileName=" + fileName
            );
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to inspect generated export file.", ex);
        }
    }

    private void writeGradebookCsv(Path assignmentDir, Assignment assignment, List<Submission> submissions) throws IOException {
        StringBuilder builder = new StringBuilder();
        builder.append("assignmentCode,studentId,status,score,remarks").append(System.lineSeparator());
        for (Submission submission : submissions) {
            builder.append(csv(assignment.getAssignmentCode())).append(',')
                    .append(csv(submission.getStudentId())).append(',')
                    .append(csv(submission.getStatus().name())).append(',')
                    .append(csv(submission.getScore() == null ? "" : String.valueOf(submission.getScore()))).append(',')
                    .append(csv(submission.getRemarks())).append(System.lineSeparator());
        }
        Files.writeString(assignmentDir.resolve("gradebook.csv"), builder.toString());
    }

    private void writeGradebookXlsx(Path assignmentDir, Assignment assignment, List<Submission> submissions) throws IOException {
        List<String> headers = List.of("Assignment Code", "Student ID", "Status", "Score", "Remarks");
        List<List<String>> rows = submissions.stream()
                .map(submission -> List.of(
                        safeString(assignment.getAssignmentCode()),
                        safeString(submission.getStudentId()),
                        submission.getStatus().name(),
                        submission.getScore() == null ? "" : String.valueOf(submission.getScore()),
                        safeString(submission.getRemarks())
                ))
                .toList();
        writeWorkbook(assignmentDir.resolve("gradebook.xlsx"), "Gradebook", headers, rows);
    }

    private void writeValidationCsv(Path assignmentDir, List<Submission> submissions) throws IOException {
        StringBuilder builder = new StringBuilder();
        builder.append("studentId,fileName,status,storagePath,workspacePath,remarks").append(System.lineSeparator());
        for (Submission submission : submissions) {
            builder.append(csv(submission.getStudentId())).append(',')
                    .append(csv(submission.getFileName())).append(',')
                    .append(csv(submission.getStatus().name())).append(',')
                    .append(csv(submission.getStoragePath())).append(',')
                    .append(csv(submission.getWorkspacePath())).append(',')
                    .append(csv(submission.getRemarks())).append(System.lineSeparator());
        }
        Files.writeString(assignmentDir.resolve("validation-audit.csv"), builder.toString());
    }

    private void writeValidationXlsx(Path assignmentDir, List<Submission> submissions) throws IOException {
        List<String> headers = List.of("Student ID", "ZIP File", "Status", "Storage Path", "Workspace Path", "Remarks");
        List<List<String>> rows = submissions.stream()
                .map(submission -> List.of(
                        safeString(submission.getStudentId()),
                        safeString(submission.getFileName()),
                        submission.getStatus().name(),
                        safeString(submission.getStoragePath()),
                        safeString(submission.getWorkspacePath()),
                        safeString(submission.getRemarks())
                ))
                .toList();
        writeWorkbook(assignmentDir.resolve("validation-audit.xlsx"), "Validation Audit", headers, rows);
    }

    private void writePlagiarismCsv(Path assignmentDir, List<PlagiarismFlag> flags) throws IOException {
        StringBuilder builder = new StringBuilder();
        builder.append("leftStudentId,rightStudentId,similarity,status,notes").append(System.lineSeparator());
        for (PlagiarismFlag flag : flags) {
            builder.append(csv(flag.getLeftStudentId())).append(',')
                    .append(csv(flag.getRightStudentId())).append(',')
                    .append(flag.getSimilarityPercent()).append(',')
                    .append(csv(flag.getStatus().name())).append(',')
                    .append(csv(flag.getNotes())).append(System.lineSeparator());
        }
        Files.writeString(assignmentDir.resolve("plagiarism-review.csv"), builder.toString());
    }

    private void writePlagiarismXlsx(Path assignmentDir, List<PlagiarismFlag> flags) throws IOException {
        List<String> headers = List.of("Left Student ID", "Right Student ID", "Similarity %", "Status", "Notes");
        List<List<String>> rows = flags.stream()
                .map(flag -> List.of(
                        safeString(flag.getLeftStudentId()),
                        safeString(flag.getRightStudentId()),
                        String.valueOf(flag.getSimilarityPercent()),
                        flag.getStatus().name(),
                        safeString(flag.getNotes())
                ))
                .toList();
        writeWorkbook(assignmentDir.resolve("plagiarism-review.xlsx"), "Plagiarism Review", headers, rows);
    }

    private void writeBatchAudit(Path assignmentDir,
                                 Assignment assignment,
                                 List<Submission> submissions,
                                 List<PlagiarismFlag> flags) throws IOException {
        long doneCount = submissions.stream().filter(submission -> submission.getStatus().name().equals("DONE")).count();
        long blockedCount = submissions.stream().filter(submission -> submission.getStatus().name().equals("PLAGIARISM_BLOCKED")).count();
        StringBuilder builder = new StringBuilder();
        builder.append("Assignment: ").append(assignment.getName()).append(System.lineSeparator());
        builder.append("Code: ").append(assignment.getAssignmentCode()).append(System.lineSeparator());
        builder.append("Semester: ").append(assignment.getSemester()).append(System.lineSeparator());
        builder.append("Status: ").append(assignment.getStatus()).append(System.lineSeparator());
        builder.append("Submissions: ").append(submissions.size()).append(System.lineSeparator());
        builder.append("Done: ").append(doneCount).append(System.lineSeparator());
        builder.append("Blocked: ").append(blockedCount).append(System.lineSeparator());
        builder.append("Flags: ").append(flags.size()).append(System.lineSeparator());
        builder.append(System.lineSeparator());
        for (Submission submission : submissions) {
            builder.append("- ")
                    .append(submission.getStudentId())
                    .append(" | ")
                    .append(submission.getStatus())
                    .append(" | score=")
                    .append(submission.getScore() == null ? "-" : submission.getScore())
                    .append(System.lineSeparator());
        }
        Files.writeString(assignmentDir.resolve("batch-audit.txt"), builder.toString());
    }

    private void writeBatchAuditPdf(Path assignmentDir,
                                    Assignment assignment,
                                    List<Submission> submissions,
                                    List<PlagiarismFlag> flags) throws IOException {
        Path output = assignmentDir.resolve("batch-audit.pdf");
        long doneCount = submissions.stream().filter(submission -> submission.getStatus().name().equals("DONE")).count();
        long blockedCount = submissions.stream().filter(submission -> submission.getStatus().name().equals("PLAGIARISM_BLOCKED")).count();

        try (OutputStream outputStream = Files.newOutputStream(output)) {
            Document document = new Document();
            PdfWriter.getInstance(document, outputStream);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Font headingFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

            document.add(new Paragraph("Batch Audit", titleFont));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Assignment: " + safeString(assignment.getName()), bodyFont));
            document.add(new Paragraph("Code: " + safeString(assignment.getAssignmentCode()), bodyFont));
            document.add(new Paragraph("Semester: " + safeString(assignment.getSemester()), bodyFont));
            document.add(new Paragraph("Status: " + safeString(assignment.getStatus()), bodyFont));
            document.add(new Paragraph("Submissions: " + submissions.size(), bodyFont));
            document.add(new Paragraph("Done: " + doneCount, bodyFont));
            document.add(new Paragraph("Blocked: " + blockedCount, bodyFont));
            document.add(new Paragraph("Plagiarism flags: " + flags.size(), bodyFont));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Submission Summary", headingFont));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(new float[]{3f, 2f, 2f});
            table.setWidthPercentage(100f);
            addPdfHeaderCell(table, "Student");
            addPdfHeaderCell(table, "Status");
            addPdfHeaderCell(table, "Score");
            for (Submission submission : submissions) {
                table.addCell(new Phrase(safeString(submission.getStudentId()), bodyFont));
                table.addCell(new Phrase(submission.getStatus().name(), bodyFont));
                table.addCell(new Phrase(submission.getScore() == null ? "-" : String.valueOf(submission.getScore()), bodyFont));
            }
            document.add(table);

            if (!flags.isEmpty()) {
                document.add(new Paragraph(" "));
                document.add(new Paragraph("Plagiarism Flags", headingFont));
                document.add(new Paragraph(" "));
                PdfPTable flagTable = new PdfPTable(new float[]{3f, 2f, 3f});
                flagTable.setWidthPercentage(100f);
                addPdfHeaderCell(flagTable, "Pair");
                addPdfHeaderCell(flagTable, "Similarity");
                addPdfHeaderCell(flagTable, "Status");
                for (PlagiarismFlag flag : flags) {
                    flagTable.addCell(new Phrase(flag.getLeftStudentId() + " <-> " + flag.getRightStudentId(), bodyFont));
                    flagTable.addCell(new Phrase(flag.getSimilarityPercent() + "%", bodyFont));
                    flagTable.addCell(new Phrase(flag.getStatus().name(), bodyFont));
                }
                document.add(flagTable);
            }

            document.close();
        } catch (DocumentException ex) {
            throw new IOException("Failed to generate batch audit PDF.", ex);
        }
    }

    private void writeWorkbook(Path file, String sheetName, List<String> headers, List<List<String>> rows) throws IOException {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); OutputStream outputStream = Files.newOutputStream(file)) {
            Sheet sheet = workbook.createSheet(sheetName);

            XSSFCellStyle headerStyle = workbook.createCellStyle();
            XSSFFont headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setUnderline(FontUnderline.SINGLE.getByteValue());
            headerStyle.setFont(headerFont);

            int rowIndex = 0;
            Row headerRow = sheet.createRow(rowIndex++);
            for (int columnIndex = 0; columnIndex < headers.size(); columnIndex++) {
                Cell cell = headerRow.createCell(columnIndex);
                cell.setCellValue(headers.get(columnIndex));
                cell.setCellStyle(headerStyle);
            }

            for (List<String> rowValues : rows) {
                Row row = sheet.createRow(rowIndex++);
                for (int columnIndex = 0; columnIndex < rowValues.size(); columnIndex++) {
                    row.createCell(columnIndex).setCellValue(rowValues.get(columnIndex));
                }
            }

            for (int columnIndex = 0; columnIndex < headers.size(); columnIndex++) {
                sheet.autoSizeColumn(columnIndex);
            }

            workbook.write(outputStream);
        }
    }

    private void addPdfHeaderCell(PdfPTable table, String value) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
        PdfPCell cell = new PdfPCell(new Phrase(value, font));
        table.addCell(cell);
    }

    private Assignment getAssignment(Long assignmentId) {
        return assignmentRepository.findById(assignmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));
    }

    private Path resolveAssignmentDir(Assignment assignment) {
        return exportsRoot.resolve(safeDirectoryName(assignment.getAssignmentCode())).normalize();
    }

    private Instant lastModified(Path path) {
        try {
            return Files.getLastModifiedTime(path).toInstant();
        } catch (IOException ex) {
            return Instant.EPOCH;
        }
    }

    private String describeFile(String fileName) {
        return switch (fileName) {
            case "gradebook.csv" -> "Per-student gradebook with current status and total score.";
            case "gradebook.xlsx" -> "Spreadsheet gradebook for teacher review and final handoff.";
            case "validation-audit.csv" -> "Upload storage paths, workspace extraction, and validation remarks.";
            case "validation-audit.xlsx" -> "Spreadsheet validation audit for filtering and teacher review.";
            case "plagiarism-review.csv" -> "Detected plagiarism pairs and teacher review state.";
            case "plagiarism-review.xlsx" -> "Spreadsheet plagiarism review queue for final evidence packs.";
            case "batch-audit.txt" -> "Teacher-facing summary of batch progress and submission outcomes.";
            case "batch-audit.pdf" -> "PDF summary pack for teacher reporting and presentation.";
            default -> "Generated export artifact.";
        };
    }

    private String formatOf(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        return dotIndex < 0 ? "FILE" : fileName.substring(dotIndex + 1).toUpperCase(Locale.ROOT);
    }

    private String safeDirectoryName(String assignmentCode) {
        String sanitized = (assignmentCode == null ? "assignment" : assignmentCode).replaceAll("[^a-zA-Z0-9_-]", "_");
        return sanitized.isBlank() ? "assignment" : sanitized;
    }

    private String safeString(String value) {
        return value == null ? "" : value;
    }

    private String csv(String value) {
        String safeValue = safeString(value).replace("\"", "\"\"");
        return "\"" + safeValue + "\"";
    }
}
