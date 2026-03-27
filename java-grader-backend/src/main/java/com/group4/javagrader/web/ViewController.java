package com.group4.javagrader.web;

import com.group4.javagrader.dto.AssignmentDetailDto;
import com.group4.javagrader.dto.AssignmentSummaryDto;
import com.group4.javagrader.dto.DashboardSummaryDto;
import com.group4.javagrader.dto.GeneratedExportDto;
import com.group4.javagrader.dto.PlagiarismFlagDto;
import com.group4.javagrader.dto.ReportDto;
import com.group4.javagrader.dto.SubmissionDto;
import com.group4.javagrader.dto.SubmissionSnapshotDto;
import com.group4.javagrader.entity.AssignmentMode;
import com.group4.javagrader.entity.PlagiarismStatus;
import com.group4.javagrader.entity.SubmissionStatus;
import com.group4.javagrader.service.AssignmentExportService;
import com.group4.javagrader.service.AssignmentService;
import com.group4.javagrader.service.DashboardService;
import com.group4.javagrader.service.PlagiarismService;
import com.group4.javagrader.service.ReportService;
import com.group4.javagrader.service.SubmissionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Controller
public class ViewController {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.systemDefault());

    private final DashboardService dashboardService;
    private final AssignmentService assignmentService;
    private final AssignmentExportService assignmentExportService;
    private final SubmissionService submissionService;
    private final PlagiarismService plagiarismService;
    private final ReportService reportService;

    public ViewController(DashboardService dashboardService,
                          AssignmentService assignmentService,
                          AssignmentExportService assignmentExportService,
                          SubmissionService submissionService,
                          PlagiarismService plagiarismService,
                          ReportService reportService) {
        this.dashboardService = dashboardService;
        this.assignmentService = assignmentService;
        this.assignmentExportService = assignmentExportService;
        this.submissionService = submissionService;
        this.plagiarismService = plagiarismService;
        this.reportService = reportService;
    }

    @GetMapping("/")
    public String index(Model model) {
        List<AssignmentSummaryDto> assignments = sortedAssignments(null, null);
        DashboardSummaryDto summary = dashboardService.getSummary();
        model.addAttribute("summary", summary);
        model.addAttribute("assignments", assignments);
        model.addAttribute("semesterOptions", semesterOptions(assignments));
        model.addAttribute("workflowCards", buildWorkflowCards(summary));
        model.addAttribute("activeSection", "dashboard");
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/assignments")
    public String assignments(@RequestParam(required = false) String semester,
                              @RequestParam(required = false) AssignmentMode mode,
                              Model model) {
        List<AssignmentSummaryDto> assignments = sortedAssignments(semester, mode);
        model.addAttribute("assignments", assignments);
        model.addAttribute("selectedSemester", semester == null ? "ALL" : semester);
        model.addAttribute("selectedMode", mode == null ? "ALL" : mode.name());
        model.addAttribute("semesterOptions", semesterOptions(sortedAssignments(null, null)));
        model.addAttribute("assignmentMetrics", buildAssignmentMetrics(assignments));
        model.addAttribute("activeSection", "assignments");
        return "assignments";
    }

    @GetMapping("/assignments/new")
    public String createAssignment(Model model) {
        model.addAttribute("semesterOptions", semesterOptions(sortedAssignments(null, null)));
        model.addAttribute("activeSection", "assignments");
        return "create-assignment";
    }

    @GetMapping("/assignments/{id}")
    public String assignmentDetail(@PathVariable Long id, Model model) {
        AssignmentDetailDto assignment = assignmentService.getAssignment(id);
        List<SubmissionView> submissions = submissionViews(id);
        model.addAttribute("assignment", assignment);
        model.addAttribute("submissions", submissions);
        model.addAttribute("pipelineSteps", buildPipelineSteps(assignment.getSubmissionSnapshot()));
        model.addAttribute("criteriaCards", buildCriteriaCards(assignment));
        model.addAttribute("activeSection", "assignments");
        return "assignment-detail";
    }

    @GetMapping("/assignments/{id}/batch")
    public String batchGrading(@PathVariable Long id, Model model) {
        AssignmentDetailDto assignment = assignmentService.getAssignment(id);
        model.addAttribute("assignment", assignment);
        model.addAttribute("submissions", submissionViews(id));
        model.addAttribute("plagiarismFlags", plagiarismService.listFlags(id, null));
        model.addAttribute("batchMetrics", buildBatchMetrics(assignment.getSubmissionSnapshot()));
        model.addAttribute("batchPolicies", buildBatchPolicies(assignment));
        model.addAttribute("activeSection", "assignments");
        return "batch-grading";
    }

    @GetMapping("/reports/{submissionId}")
    public String report(@PathVariable Long submissionId, Model model) {
        ReportDto report = reportService.getReportForSubmission(submissionId);
        model.addAttribute("report", report);
        model.addAttribute("generatedAt", formatInstant(report.getGeneratedAt()));
        model.addAttribute("activeSection", "assignments");
        return "report";
    }

    @GetMapping("/plagiarism")
    public String plagiarism(@RequestParam(required = false) Long assignmentId,
                             @RequestParam(required = false) PlagiarismStatus status,
                             Model model) {
        List<AssignmentSummaryDto> assignments = sortedAssignments(null, null);
        List<PlagiarismFlagDto> flags = plagiarismService.listFlags(assignmentId, status);
        model.addAttribute("flags", flags);
        model.addAttribute("assignments", assignments);
        model.addAttribute("selectedAssignmentId", assignmentId);
        model.addAttribute("selectedStatus", status == null ? "ALL" : status.name());
        model.addAttribute("statuses", PlagiarismStatus.values());
        model.addAttribute("activeSection", "plagiarism");
        return "plagiarism";
    }

    @GetMapping("/exports")
    public String exports(@RequestParam(required = false) Long assignmentId, Model model) {
        List<AssignmentSummaryDto> assignments = sortedAssignments(null, null);
        AssignmentSummaryDto selectedAssignment = assignments.stream()
                .filter(item -> Objects.equals(item.getId(), assignmentId))
                .findFirst()
                .orElse(assignments.isEmpty() ? null : assignments.get(0));
        List<GeneratedExportDto> generatedExports = selectedAssignment == null
                ? List.of()
                : assignmentExportService.listGeneratedExports(selectedAssignment.getId());
        model.addAttribute("assignments", assignments);
        model.addAttribute("selectedAssignment", selectedAssignment);
        model.addAttribute("generatedExports", generatedExports);
        model.addAttribute("exportPacks", buildExportPacks());
        model.addAttribute("activeSection", "exports");
        return "exports";
    }

    @GetMapping("/create-assignment")
    public String legacyCreateAssignment() {
        return "redirect:/assignments/new";
    }

    @GetMapping("/assignment-detail")
    public String legacyAssignmentDetail() {
        return "redirect:/assignments/" + defaultAssignmentId();
    }

    @GetMapping("/batch-grading")
    public String legacyBatchGrading() {
        return "redirect:/assignments/" + defaultAssignmentId() + "/batch";
    }

    @GetMapping("/report")
    public String legacyReport() {
        Long reportId = defaultReportSubmissionId();
        return reportId == null ? "redirect:/exports" : "redirect:/reports/" + reportId;
    }

    private List<AssignmentSummaryDto> sortedAssignments(String semester, AssignmentMode mode) {
        return assignmentService.listAssignments(semester, mode).stream()
                .sorted(Comparator.comparing(AssignmentSummaryDto::getId).reversed())
                .toList();
    }

    private List<String> semesterOptions(List<AssignmentSummaryDto> assignments) {
        return assignments.stream()
                .map(AssignmentSummaryDto::getSemester)
                .filter(semester -> semester != null && !semester.isBlank())
                .distinct()
                .toList();
    }

    private List<WorkflowCard> buildWorkflowCards(DashboardSummaryDto summary) {
        return List.of(
                new WorkflowCard("Configure assignment", "Semester, problems, criteria, and rule config", summary.getTotalAssignments(), "neutral"),
                new WorkflowCard("Upload and validate", "Submission intake and structure checks", summary.getTotalSubmissions(), "info"),
                new WorkflowCard("Plagiarism gate", "AST similarity before grading", summary.getPlagiarismBlockedCount(), "danger"),
                new WorkflowCard("Batch grade", "Async grading, review, and exports", summary.getGradingCount(), "success")
        );
    }

    private List<MetricCard> buildAssignmentMetrics(List<AssignmentSummaryDto> assignments) {
        long javaCore = assignments.stream().filter(assignment -> assignment.getMode() == AssignmentMode.JAVA_CORE).count();
        long oop = assignments.stream().filter(assignment -> assignment.getMode() == AssignmentMode.OOP).count();
        long grading = assignments.stream().filter(assignment -> "GRADING".equalsIgnoreCase(assignment.getStatus())).count();
        return List.of(
                new MetricCard("Assignments", assignments.size(), "All configured workspaces", "neutral"),
                new MetricCard("Java Core", javaCore, "I/O and exact output checks", "info"),
                new MetricCard("OOP", oop, "Rule-based grading profile", "success"),
                new MetricCard("Active grading", grading, "Assignments currently in grading", "warning")
        );
    }

    private List<PipelineStep> buildPipelineSteps(SubmissionSnapshotDto snapshot) {
        return List.of(
                new PipelineStep("Assignment setup", "Problems and criteria are defined.", "READY", "success", 1),
                new PipelineStep("Submission intake", "Student ZIPs are tracked under the assignment.", "TRACKING", "info",
                        snapshot.getQueued() + snapshot.getGrading() + snapshot.getDone() + snapshot.getFailed() + snapshot.getPlagiarismBlocked()),
                new PipelineStep("Plagiarism gate", "Blocked submissions require manual review.", "REVIEW", "danger", snapshot.getPlagiarismBlocked()),
                new PipelineStep("Batch execution", "Only cleared submissions enter the worker queue.", "RUNNING", "warning", snapshot.getGrading())
        );
    }

    private List<MetricCard> buildBatchMetrics(SubmissionSnapshotDto snapshot) {
        return List.of(
                new MetricCard("Queued", snapshot.getQueued(), "Waiting for worker pickup", "neutral"),
                new MetricCard("Grading", snapshot.getGrading(), "Currently being processed", "info"),
                new MetricCard("Done", snapshot.getDone(), "Reports available for review", "success"),
                new MetricCard("Failed / blocked", snapshot.getFailed() + snapshot.getPlagiarismBlocked(), "Requires follow-up", "danger")
        );
    }

    private List<PolicyCard> buildBatchPolicies(AssignmentDetailDto assignment) {
        return List.of(
                new PolicyCard("Assignment code", assignment.getAssignmentCode(), "Batch routing can bind this workspace to submission naming conventions."),
                new PolicyCard("Mode profile", assignment.getMode().name(), "Batch policy follows the selected grading mode instead of one fixed pipeline."),
                new PolicyCard("Worker pool", "Configurable target K=4", "Scale parallelism based on machine capacity and assignment complexity."),
                new PolicyCard("Plagiarism threshold", assignment.getPlagiarismThreshold() + "%", "Submissions above threshold are blocked before entering the queue."),
                new PolicyCard("Normalization", assignment.getNormalizationRules(), "Output comparison policy is stored at assignment level."),
                new PolicyCard("Logic / OOP split", assignment.getLogicWeight() + " / " + assignment.getOopWeight(), "Global score composition is visible before the queue starts."),
                new PolicyCard("Problem-aware grading", assignment.getProblems().size() + " problem(s)", "Each problem keeps its own entrypoint and weight split.")
        );
    }

    private List<PolicyCard> buildCriteriaCards(AssignmentDetailDto assignment) {
        return List.of(
                new PolicyCard("Assignment code", assignment.getAssignmentCode(), "Used to match assignment-specific criteria and naming rules."),
                new PolicyCard("Semester", assignment.getSemester(), "Supports organization and final export by academic term."),
                new PolicyCard("Mode", assignment.getMode().name(), "Matches the SRS split between Java Core and OOP."),
                new PolicyCard("Normalization", assignment.getNormalizationRules(), "Keeps output comparison rules visible at workspace level."),
                new PolicyCard("Plagiarism gate", assignment.getPlagiarismThreshold() + "%", "Threshold is configurable per assignment."),
                new PolicyCard("Logic / OOP split", assignment.getLogicWeight() + " / " + assignment.getOopWeight(), "Global grading weights stay explicit for teacher review."),
                new PolicyCard("Description doc", assignment.getDescriptionFileName() == null ? "Not attached yet" : assignment.getDescriptionFileName(),
                        "Stored assignment description asset available for teacher download."),
                new PolicyCard("Rule config", assignment.getRuleConfigFileName() == null ? "Default rule set" : assignment.getRuleConfigFileName(),
                        "Stored OOP rule-config asset applied at assignment scope."),
                new PolicyCard("Problem count", String.valueOf(assignment.getProblems().size()), "Each problem has its own entrypoint, test cases, and config.")
        );
    }

    private List<ExportPack> buildExportPacks() {
        return List.of(
                new ExportPack("Gradebook", "Per-student current status, score, and remarks in CSV or XLSX.", "CSV / XLSX"),
                new ExportPack("Validation Audit", "Storage path, workspace extraction, and validation notes in CSV or XLSX.", "CSV / XLSX"),
                new ExportPack("Plagiarism Review", "Flagged pairs and teacher review state in CSV or XLSX.", "CSV / XLSX"),
                new ExportPack("Batch Audit", "Teacher-facing assignment summary in TXT and presentation-ready PDF.", "TXT / PDF")
        );
    }

    private List<SubmissionView> submissionViews(Long assignmentId) {
        return submissionService.listByAssignment(assignmentId).stream()
                .sorted(Comparator.comparing(SubmissionDto::getSubmittedAt, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(submission -> new SubmissionView(
                        submission.getId(),
                        submission.getStudentId(),
                        submission.getFileName(),
                        formatInstant(submission.getSubmittedAt()),
                        submission.getStatus().name().replace('_', ' '),
                        statusTone(submission.getStatus()),
                        submission.getScore(),
                        submission.getRemarks(),
                        submission.getStatus() == SubmissionStatus.DONE
                ))
                .toList();
    }

    private String statusTone(SubmissionStatus status) {
        return switch (status) {
            case VALIDATED, DONE -> "success";
            case UPLOADED, QUEUED -> "neutral";
            case GRADING -> "info";
            case PLAGIARISM_BLOCKED -> "danger";
            case REJECTED, FAILED_COMPILE, FAILED_TESTS -> "warning";
        };
    }

    private Long defaultAssignmentId() {
        return sortedAssignments(null, null).stream()
                .findFirst()
                .map(AssignmentSummaryDto::getId)
                .orElseThrow(() -> new IllegalStateException("No assignment available"));
    }

    private Long defaultReportSubmissionId() {
        List<AssignmentSummaryDto> assignments = sortedAssignments(null, null);
        if (assignments.isEmpty()) {
            return null;
        }
        return submissionService.listByAssignment(assignments.get(0).getId()).stream()
                .filter(submission -> submission.getStatus() == SubmissionStatus.DONE)
                .map(SubmissionDto::getId)
                .findFirst()
                .orElse(null);
    }

    private String formatInstant(Instant instant) {
        return instant == null ? "-" : DATE_TIME_FORMATTER.format(instant);
    }

    private static class WorkflowCard {
        private final String title;
        private final String description;
        private final long value;
        private final String tone;

        private WorkflowCard(String title, String description, long value, String tone) {
            this.title = title;
            this.description = description;
            this.value = value;
            this.tone = tone;
        }

        public String getTitle() {
            return title;
        }

        public String getDescription() {
            return description;
        }

        public long getValue() {
            return value;
        }

        public String getTone() {
            return tone;
        }
    }

    private static class MetricCard {
        private final String title;
        private final long value;
        private final String description;
        private final String tone;

        private MetricCard(String title, long value, String description, String tone) {
            this.title = title;
            this.value = value;
            this.description = description;
            this.tone = tone;
        }

        public String getTitle() {
            return title;
        }

        public long getValue() {
            return value;
        }

        public String getDescription() {
            return description;
        }

        public String getTone() {
            return tone;
        }
    }

    private static class PipelineStep {
        private final String title;
        private final String description;
        private final String state;
        private final String tone;
        private final long value;

        private PipelineStep(String title, String description, String state, String tone, long value) {
            this.title = title;
            this.description = description;
            this.state = state;
            this.tone = tone;
            this.value = value;
        }

        public String getTitle() {
            return title;
        }

        public String getDescription() {
            return description;
        }

        public String getState() {
            return state;
        }

        public String getTone() {
            return tone;
        }

        public long getValue() {
            return value;
        }
    }

    private static class PolicyCard {
        private final String title;
        private final String value;
        private final String description;

        private PolicyCard(String title, String value, String description) {
            this.title = title;
            this.value = value;
            this.description = description;
        }

        public String getTitle() {
            return title;
        }

        public String getValue() {
            return value;
        }

        public String getDescription() {
            return description;
        }
    }

    private static class ExportPack {
        private final String title;
        private final String description;
        private final String format;

        private ExportPack(String title, String description, String format) {
            this.title = title;
            this.description = description;
            this.format = format;
        }

        public String getTitle() {
            return title;
        }

        public String getDescription() {
            return description;
        }

        public String getFormat() {
            return format;
        }
    }

    private static class SubmissionView {
        private final Long id;
        private final String studentId;
        private final String fileName;
        private final String submittedAt;
        private final String statusLabel;
        private final String statusTone;
        private final Double score;
        private final String remarks;
        private final boolean reportReady;

        private SubmissionView(Long id,
                               String studentId,
                               String fileName,
                               String submittedAt,
                               String statusLabel,
                               String statusTone,
                               Double score,
                               String remarks,
                               boolean reportReady) {
            this.id = id;
            this.studentId = studentId;
            this.fileName = fileName;
            this.submittedAt = submittedAt;
            this.statusLabel = statusLabel;
            this.statusTone = statusTone;
            this.score = score;
            this.remarks = remarks;
            this.reportReady = reportReady;
        }

        public Long getId() {
            return id;
        }

        public String getStudentId() {
            return studentId;
        }

        public String getFileName() {
            return fileName;
        }

        public String getSubmittedAt() {
            return submittedAt;
        }

        public String getStatusLabel() {
            return statusLabel;
        }

        public String getStatusTone() {
            return statusTone;
        }

        public Double getScore() {
            return score;
        }

        public String getRemarks() {
            return remarks;
        }

        public boolean isReportReady() {
            return reportReady;
        }
    }
}
