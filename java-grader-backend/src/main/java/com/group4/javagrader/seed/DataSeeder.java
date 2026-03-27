package com.group4.javagrader.seed;

import com.group4.javagrader.entity.Assignment;
import com.group4.javagrader.entity.AssignmentMode;
import com.group4.javagrader.entity.PlagiarismFlag;
import com.group4.javagrader.entity.PlagiarismStatus;
import com.group4.javagrader.entity.Problem;
import com.group4.javagrader.entity.Report;
import com.group4.javagrader.entity.Submission;
import com.group4.javagrader.entity.SubmissionStatus;
import com.group4.javagrader.repository.AssignmentRepository;
import com.group4.javagrader.repository.PlagiarismFlagRepository;
import com.group4.javagrader.repository.ReportRepository;
import com.group4.javagrader.repository.SubmissionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@ConditionalOnProperty(prefix = "app.seed", name = "enabled", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String SEMESTER = "Spring 2026";
    private static final String DETAIL_ASSIGNMENT_NAME = "OOP - Student Management Project";
    private static final String[] STUDENTS = {
            "SE16001", "SE16002", "SE16003", "SE16004", "SE16005",
            "SE16006", "SE16007", "SE16008", "SE16009", "SE16010",
            "SE16011", "SE16012", "SE16013", "SE16014", "SE16015"
    };

    private final AssignmentRepository assignmentRepository;
    private final SubmissionRepository submissionRepository;
    private final PlagiarismFlagRepository plagiarismFlagRepository;
    private final ReportRepository reportRepository;

    public DataSeeder(AssignmentRepository assignmentRepository,
                      SubmissionRepository submissionRepository,
                      PlagiarismFlagRepository plagiarismFlagRepository,
                      ReportRepository reportRepository) {
        this.assignmentRepository = assignmentRepository;
        this.submissionRepository = submissionRepository;
        this.plagiarismFlagRepository = plagiarismFlagRepository;
        this.reportRepository = reportRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (assignmentRepository.count() > 0) {
            log.info("Seed data already present, skipping seeding.");
            return;
        }

        List<AssignmentSeed> assignmentSeeds = buildAssignmentSeeds();
        Map<String, Assignment> assignments = new LinkedHashMap<>();
        Map<String, Integer> submissionTargets = new LinkedHashMap<>();
        for (AssignmentSeed seed : assignmentSeeds) {
            Assignment persisted = persistAssignment(seed);
            assignments.put(seed.getName(), persisted);
            submissionTargets.put(seed.getName(), seed.getTargetSubmissions());
        }

        List<Submission> submissions = seedSubmissions(assignments, submissionTargets);
        submissionRepository.saveAll(submissions);

        List<PlagiarismFlag> flags = seedPlagiarismFlags(assignments, submissions);
        plagiarismFlagRepository.saveAll(flags);

        List<Report> reports = seedReports(submissions);
        reportRepository.saveAll(reports);

        logSummary(assignments.values().size(), submissions, flags);
    }

    private void logSummary(int assignmentCount, List<Submission> submissions, List<PlagiarismFlag> flags) {
        Map<SubmissionStatus, Long> submissionCounts = submissions.stream()
                .collect(Collectors.groupingBy(Submission::getStatus, Collectors.counting()));
        Map<PlagiarismStatus, Long> flagCounts = flags.stream()
                .collect(Collectors.groupingBy(PlagiarismFlag::getStatus, Collectors.counting()));
        log.info("Seed summary -> assignments: {}, submissions: {}, status counts: {}",
                assignmentCount, submissions.size(), submissionCounts);
        log.info("Plagiarism counts: {}", flagCounts);
    }

    private List<AssignmentSeed> buildAssignmentSeeds() {
        return List.of(
                new AssignmentSeed("Java Core - Loops and Arrays", AssignmentMode.JAVA_CORE,
                        "Basic input, loops, arrays", "GRADING", 45),
                new AssignmentSeed("OOP - Inheritance and Polymorphism", AssignmentMode.OOP,
                        "Class design, extends, override", "DONE", 60),
                new AssignmentSeed("File I/O Practice", AssignmentMode.JAVA_CORE,
                        "Read/write text files and validate output", "VALIDATING", 24),
                new AssignmentSeed(DETAIL_ASSIGNMENT_NAME, AssignmentMode.OOP,
                        "Classes, relationships, rule validation", "PLAGIARISM_BLOCKED", 12),
                new AssignmentSeed("Java Streams Challenge", AssignmentMode.JAVA_CORE,
                        "Stream transformations and collectors", "DONE", 60),
                new AssignmentSeed("Concurrency Fundamentals", AssignmentMode.OOP,
                        "Threads and synchronization", "GRADING", 60),
                new AssignmentSeed("Collections Deep Dive", AssignmentMode.JAVA_CORE,
                        "Advanced list/map operations", "DONE", 60),
                new AssignmentSeed("OOP Design Patterns", AssignmentMode.OOP,
                        "Singleton, Factory, Strategy", "DONE", 72),
                new AssignmentSeed("Exception Handling", AssignmentMode.JAVA_CORE,
                        "Try/catch patterns", "GRADING", 75),
                new AssignmentSeed("Generics Workshop", AssignmentMode.JAVA_CORE,
                        "Parameterized types", "DONE", 72),
                new AssignmentSeed("Unit Testing Lab", AssignmentMode.JAVA_CORE,
                        "JUnit scenarios", "DONE", 90),
                new AssignmentSeed("OOP Advanced Modeling", AssignmentMode.OOP,
                        "Domain driven design", "GRADING", 90)
        );
    }

    private Assignment persistAssignment(AssignmentSeed seed) {
        Assignment assignment = new Assignment();
        String slug = slugify(seed.getName());
        boolean oopMode = seed.getMode() == AssignmentMode.OOP;
        assignment.setName(seed.getName());
        assignment.setAssignmentCode(DETAIL_ASSIGNMENT_NAME.equals(seed.getName()) ? "MIDTERM-OOP" : slug.toUpperCase());
        assignment.setMode(seed.getMode());
        assignment.setSemester(SEMESTER);
        assignment.setDescription(seed.getDescription());
        assignment.setDescriptionFileName(slug + ".pdf");
        assignment.setNormalizationRules("TRIM + NORMALIZE_NEWLINE");
        assignment.setPlagiarismThreshold(70);
        assignment.setLogicWeight(oopMode ? 0.6 : 1.0);
        assignment.setOopWeight(oopMode ? 0.4 : 0.0);
        assignment.setRuleConfigFileName(oopMode ? slug + "-rules.json" : null);
        assignment.setStatus(seed.getStatus());
        assignment.setCreatedAt(Instant.now());
        assignment.getProblems().clear();

        if (DETAIL_ASSIGNMENT_NAME.equals(seed.getName())) {
            assignment.addProblem(buildProblem("Problem 1 · Class Design Basics",
                    "Encapsulation, constructor, field access", "Main", 3, 0.6, 0.4, true));
            assignment.addProblem(buildProblem("Problem 2 · Inheritance Engine",
                    "Base class usage and overriding behavior", "InheritanceEngine", 3, 0.5, 0.5, true));
            assignment.addProblem(buildProblem("Problem 3 · Collection Operations",
                    "List handling and output formatting", "CollectionsModule", 4, 0.4, 0.6, true));
        } else {
            assignment.addProblem(buildProblem(
                    seed.getName() + " Problem",
                    "Auto-generated practice scenario",
                    "Main",
                    5,
                    0.5,
                    0.5,
                    oopMode));
        }
        return assignmentRepository.save(assignment);
    }

    private Problem buildProblem(String title, String description, String entryPoint,
                                 int testCases, double logicWeight, double oopWeight, boolean oopMode) {
        Problem problem = new Problem();
        problem.setTitle(title);
        problem.setDescription(description);
        problem.setEntryPoint(entryPoint);
        problem.setTestCaseCount(testCases);
        problem.setLogicWeight(logicWeight);
        problem.setOopWeight(oopWeight);
        problem.setConfigJson(defaultProblemConfigJson(testCases, oopMode));
        return problem;
    }

    private String defaultProblemConfigJson(int testCases, boolean oopMode) {
        int safeCount = Math.max(1, testCases);
        StringBuilder builder = new StringBuilder("{\"testCases\":[");
        for (int index = 1; index <= safeCount; index++) {
            if (index > 1) {
                builder.append(",");
            }
            builder.append("{\"id\":\"TC-");
            if (index < 10) {
                builder.append("0");
            }
            builder.append(index).append("\",\"expectedExitCode\":0}");
        }
        builder.append("]");
        if (oopMode) {
            builder.append(",\"oopRules\":{")
                    .append("\"minClassCount\":2,")
                    .append("\"requirePackageDeclaration\":true")
                    .append("}");
        }
        builder.append("}");
        return builder.toString();
    }

    private List<Submission> seedSubmissions(Map<String, Assignment> assignments,
                                             Map<String, Integer> submissionTargets) {
        Map<SubmissionStatus, Integer> remainingKpi = new EnumMap<>(SubmissionStatus.class);
        remainingKpi.put(SubmissionStatus.GRADING, 5);
        remainingKpi.put(SubmissionStatus.FAILED_COMPILE, 4);
        remainingKpi.put(SubmissionStatus.FAILED_TESTS, 5);
        remainingKpi.put(SubmissionStatus.PLAGIARISM_BLOCKED, 3);

        List<Submission> submissions = new ArrayList<>();
        Assignment detailAssignment = assignments.get(DETAIL_ASSIGNMENT_NAME);
        submissions.addAll(seedStudentManagementSubmissions(detailAssignment, remainingKpi));

        for (Map.Entry<String, Assignment> entry : assignments.entrySet()) {
            if (DETAIL_ASSIGNMENT_NAME.equals(entry.getKey())) {
                continue;
            }
            int count = submissionTargets.getOrDefault(entry.getKey(), 60);
            submissions.addAll(generateSubmissionsForAssignment(entry.getValue(), count, remainingKpi));
        }
        return submissions;
    }

    private List<Submission> seedStudentManagementSubmissions(Assignment assignment,
                                                              Map<SubmissionStatus, Integer> remaining) {
        if (assignment == null) {
            return List.of();
        }
        List<StudentSubmissionSeed> seeds = List.of(
                new StudentSubmissionSeed("SE16001", SubmissionStatus.DONE, 8.5,
                        "Validated ZIP · report generated"),
                new StudentSubmissionSeed("SE16002", SubmissionStatus.QUEUED, null,
                        "Awaiting plagiarism review"),
                new StudentSubmissionSeed("SE16003", SubmissionStatus.FAILED_COMPILE, null,
                        "Compilation error on Student.java"),
                new StudentSubmissionSeed("SE16004", SubmissionStatus.PLAGIARISM_BLOCKED, null,
                        "Similarity 88% between peers"),
                new StudentSubmissionSeed("SE16005", SubmissionStatus.GRADING, null,
                        "Auto grader running batch tests"),
                new StudentSubmissionSeed("SE16006", SubmissionStatus.FAILED_TESTS, null,
                        "Failed TC-03 (input validation)"),
                new StudentSubmissionSeed("SE16007", SubmissionStatus.DONE, 9.0,
                        "Re-run succeeded after fix"),
                new StudentSubmissionSeed("SE16008", SubmissionStatus.QUEUED, null,
                        "Queued for manual verification"),
                new StudentSubmissionSeed("SE16009", SubmissionStatus.DONE, 7.8,
                        "Graded with minor deductions"),
                new StudentSubmissionSeed("SE16010", SubmissionStatus.DONE, 7.6,
                        "Graded with formatting notice"),
                new StudentSubmissionSeed("SE16011", SubmissionStatus.GRADING, null,
                        "Auto grader validating output"),
                new StudentSubmissionSeed("SE16012", SubmissionStatus.QUEUED, null,
                        "Waiting for compile check slot")
        );

        List<Submission> submissions = new ArrayList<>();
        long offset = 0;
        for (StudentSubmissionSeed seed : seeds) {
            Submission submission = new Submission();
            submission.setAssignment(assignment);
            submission.setStudentId(seed.getStudentId());
            submission.setFileName(seed.getStudentId().toLowerCase() + "_submission.zip");
            submission.setSubmittedAt(Instant.now().minusSeconds(300L * ++offset));
            SubmissionStatus status = seed.getStatus();
            if (status != null) {
                consumeKpi(remaining, status);
            } else {
                status = nextStatus(remaining);
            }
            submission.setStatus(status);
            submission.setScore(seed.getScore());
            submission.setRemarks(seed.getRemarks());
            submissions.add(submission);
        }
        return submissions;
    }

    private List<Submission> generateSubmissionsForAssignment(Assignment assignment, int count,
                                                              Map<SubmissionStatus, Integer> remaining) {
        List<Submission> submissions = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            Submission submission = new Submission();
            submission.setAssignment(assignment);
            String studentId = STUDENTS[i % STUDENTS.length];
            submission.setStudentId(studentId);
            submission.setFileName(studentId.toLowerCase() + "_" + slugify(assignment.getName()) + ".zip");
            submission.setSubmittedAt(Instant.now().minusSeconds(120L * (i + 1)));
            SubmissionStatus status = nextStatus(remaining);
            submission.setStatus(status);
            if (status == SubmissionStatus.DONE) {
                submission.setScore(7.0 + (i % 4));
            }
            submission.setRemarks(buildRemark(status));
            submissions.add(submission);
        }
        return submissions;
    }

    private SubmissionStatus nextStatus(Map<SubmissionStatus, Integer> remaining) {
        for (SubmissionStatus status : List.of(SubmissionStatus.GRADING,
                SubmissionStatus.PLAGIARISM_BLOCKED,
                SubmissionStatus.FAILED_COMPILE,
                SubmissionStatus.FAILED_TESTS)) {
            Integer left = remaining.get(status);
            if (left != null && left > 0) {
                remaining.put(status, left - 1);
                return status;
            }
        }
        return SubmissionStatus.DONE;
    }

    private void consumeKpi(Map<SubmissionStatus, Integer> remaining, SubmissionStatus status) {
        Integer left = remaining.get(status);
        if (left != null && left > 0) {
            remaining.put(status, left - 1);
        }
    }

    private String buildRemark(SubmissionStatus status) {
        switch (status) {
            case GRADING:
                return "Auto grading in progress";
            case FAILED_COMPILE:
                return "Compilation failed during javac run";
            case FAILED_TESTS:
                return "One or more test cases failed";
            case PLAGIARISM_BLOCKED:
                return "Blocked pending plagiarism review";
            case QUEUED:
                return "Queued for grading";
            default:
                return "Submission synced";
        }
    }

    private String slugify(String name) {
        return name.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("-+", "-");
    }

    private List<PlagiarismFlag> seedPlagiarismFlags(Map<String, Assignment> assignments,
                                                      List<Submission> submissions) {
        Assignment target = assignments.get(DETAIL_ASSIGNMENT_NAME);
        if (target == null) {
            return List.of();
        }
        List<PlagiarismFlagSeed> seeds = List.of(
                new PlagiarismFlagSeed("SE16002", "SE16008", 88, PlagiarismStatus.BLOCKED),
                new PlagiarismFlagSeed("SE16005", "SE16011", 74, PlagiarismStatus.FLAGGED),
                new PlagiarismFlagSeed("SE16004", "SE16012", 66, PlagiarismStatus.REVIEWED),
                new PlagiarismFlagSeed("SE16007", "SE16015", 91, PlagiarismStatus.BLOCKED),
                new PlagiarismFlagSeed("SE16003", "SE16009", 70, PlagiarismStatus.FLAGGED),
                new PlagiarismFlagSeed("SE16006", "SE16010", 65, PlagiarismStatus.REVIEWED)
        );

        List<PlagiarismFlag> flags = new ArrayList<>();
        for (PlagiarismFlagSeed seed : seeds) {
            PlagiarismFlag flag = new PlagiarismFlag();
            flag.setAssignment(target);
            flag.setLeftStudentId(seed.getLeftStudent());
            flag.setRightStudentId(seed.getRightStudent());
            flag.setLeftSubmissionId(findSubmissionId(submissions, target, seed.getLeftStudent()));
            flag.setRightSubmissionId(findSubmissionId(submissions, target, seed.getRightStudent()));
            flag.setSimilarityPercent(seed.getSimilarity());
            flag.setStatus(seed.getStatus());
            flag.setNotes("Seeded flag based on mock data");
            flag.setReviewedAt(seed.getStatus() == PlagiarismStatus.REVIEWED ? Instant.now() : null);
            flags.add(flag);
        }
        return flags;
    }

    private Long findSubmissionId(List<Submission> submissions, Assignment assignment, String studentId) {
        return submissions.stream()
                .filter(s -> s.getAssignment().equals(assignment) && s.getStudentId().equals(studentId))
                .findFirst()
                .map(Submission::getId)
                .orElse(null);
    }

    private List<Report> seedReports(List<Submission> submissions) {
        List<Report> reports = new ArrayList<>();
        for (Submission submission : submissions) {
            if (submission.getStatus() != SubmissionStatus.DONE || submission.getScore() == null) {
                continue;
            }
            Report report = new Report();
            report.setSubmission(submission);
            report.setGeneratedAt(Instant.now());
            report.setSummary("Score " + submission.getScore() + " / 10 for " + submission.getStudentId());
            report.setDownloadUrl("https://example.com/reports/" + submission.getStudentId() + ".pdf");
            report.setDetailJson(buildReportDetailJson());
            report.setDetailText("Includes per-problem, test case, and OOP violation breakdowns.");
            submission.attachReport(report);
            reports.add(report);
        }
        return reports;
    }

    private String buildReportDetailJson() {
        return "{" +
                "\"passedTestCases\":2," +
                "\"totalTestCases\":3," +
                "\"problems\":[{" +
                "\"title\":\"Problem 1 · Class Design\",\"score\":3.0,\"max\":3.0},{" +
                "\"title\":\"Problem 2 · Inheritance\",\"score\":2.5,\"max\":3.0},{" +
                "\"title\":\"Problem 3 · Collection Operations\",\"score\":3.0,\"max\":4.0}]," +
                "\"testCases\":[{" +
                "\"id\":\"TC-01\",\"result\":\"PASS\",\"expected\":\"User Alice created.\",\"actual\":\"User Alice created.\",\"weight\":20},{" +
                "\"id\":\"TC-02\",\"result\":\"PASS\",\"expected\":\"Invalid input error.\",\"actual\":\"Invalid input error.\",\"weight\":40},{" +
                "\"id\":\"TC-03\",\"result\":\"FAIL\",\"expected\":\"Invalid input error.\",\"actual\":\"Input not valid\",\"weight\":40}]," +
                "\"logs\":[\"[INFO] Compiling submission\",\"[INFO] javac Main.java Student.java Manager.java\",\"[INFO] Compilation success.\"]," +
                "\"oopViolations\":[{" +
                "\"rule\":\"Encapsulation\",\"detail\":\"Field studentName is public\",\"severity\":\"Minor\",\"penalty\":-0.5},{" +
                "\"rule\":\"Override Annotation\",\"detail\":\"Missing @Override on toString()\",\"severity\":\"Minor\",\"penalty\":-1.0}]" +
                "}";
    }

    private static class AssignmentSeed {
        private final String name;
        private final AssignmentMode mode;
        private final String description;
        private final String status;
        private final int targetSubmissions;

        private AssignmentSeed(String name, AssignmentMode mode, String description, String status, int targetSubmissions) {
            this.name = name;
            this.mode = mode;
            this.description = description;
            this.status = status;
            this.targetSubmissions = targetSubmissions;
        }

        public String getName() {
            return name;
        }

        public AssignmentMode getMode() {
            return mode;
        }

        public String getDescription() {
            return description;
        }

        public String getStatus() {
            return status;
        }

        public int getTargetSubmissions() {
            return targetSubmissions;
        }
    }

    private static class PlagiarismFlagSeed {
        private final String leftStudent;
        private final String rightStudent;
        private final int similarity;
        private final PlagiarismStatus status;

        private PlagiarismFlagSeed(String leftStudent, String rightStudent, int similarity, PlagiarismStatus status) {
            this.leftStudent = leftStudent;
            this.rightStudent = rightStudent;
            this.similarity = similarity;
            this.status = status;
        }

        public String getLeftStudent() {
            return leftStudent;
        }

        public String getRightStudent() {
            return rightStudent;
        }

        public int getSimilarity() {
            return similarity;
        }

        public PlagiarismStatus getStatus() {
            return status;
        }
    }

    private static class StudentSubmissionSeed {
        private final String studentId;
        private final SubmissionStatus status;
        private final Double score;
        private final String remarks;

        private StudentSubmissionSeed(String studentId, SubmissionStatus status, Double score, String remarks) {
            this.studentId = studentId;
            this.status = status;
            this.score = score;
            this.remarks = remarks;
        }

        public String getStudentId() {
            return studentId;
        }

        public SubmissionStatus getStatus() {
            return status;
        }

        public Double getScore() {
            return score;
        }

        public String getRemarks() {
            return remarks;
        }
    }
}
