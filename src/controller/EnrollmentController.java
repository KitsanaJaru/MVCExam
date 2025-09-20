package controller;

import model.*;
import model.auth.AuthManager;
import model.rules.*;
import model.Enrollment;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class EnrollmentController {
    private final Path base = Paths.get("data");
    private final Path studentsCsv    = base.resolve("students.csv");
    private final Path subjectsCsv    = base.resolve("subjects.csv");
    private final Path enrollmentsCsv = base.resolve("enrollments.csv");

    private List<String[]> readCsv(Path p){
        try {
            var lines = Files.readAllLines(p, StandardCharsets.UTF_8);
            if (lines.isEmpty()) return List.of();
            var rows = new ArrayList<String[]>();
            for (int i=1;i<lines.size();i++){
                var line = lines.get(i).trim(); if(line.isEmpty()) continue;
                rows.add(line.split(",", -1));
            }
            return rows;
        } catch (IOException e){ return List.of(); }
    }
    private static String g(String[] r,int i){ 
        return i<r.length ? r[i] : ""; 
    }
    private static int pi(String[] r,int i){ 
        try{ 
            return Integer.parseInt(g(r,i)); 
        }catch(Exception e){ 
            return 0; 
        } 
    }

    public List<Student> allStudents(){
        var out = new ArrayList<Student>();
        for (var r: readCsv(studentsCsv)){
            var s = new Student();
            s.studentId=g(r,0); s.prefix=g(r,1); s.firstName=g(r,2); s.lastName=g(r,3);
            s.birthdate=g(r,4); s.currentSchool=g(r,5); s.email=g(r,6);
            out.add(s);
        } return out;
    }
    public Optional<Student> findStudent(String id){
        for (var s: allStudents()) if (id.equals(s.studentId)) return Optional.of(s);
        return Optional.empty();
    }

    public List<Subject> allSubjects(){
        var out = new ArrayList<Subject>();
        for (var r: readCsv(subjectsCsv)){
            var s = new Subject();
            s.subjectId=g(r,0); s.name=g(r,1); s.credits=pi(r,2); s.teacher=g(r,3);
            s.prereqId=g(r,4); s.maxCapacity=pi(r,5); s.currentEnrolled=pi(r,6);
            out.add(s);
        } return out;
    }
    public Optional<Subject> findSubject(String id){
        for (var s: allSubjects()) if (id.equals(s.subjectId)) return Optional.of(s);
        return Optional.empty();
    }

    public List<Enrollment> allEnrollments(){
        var out = new ArrayList<Enrollment>();
        for (var r: readCsv(enrollmentsCsv)){
            var e = new Enrollment();
            e.studentId=g(r,0); e.subjectId=g(r,1); e.status=g(r,2); e.enrolledAt=g(r,3);
            out.add(e);
        } return out;
    }

    public List<Subject> availableSubjectsFor(String studentId){
        var taken = allEnrollments().stream()
          .filter(e -> studentId.equals(e.studentId))
          .map(e -> e.subjectId).collect(Collectors.toSet());
        var out = new ArrayList<Subject>();
        for (var s: allSubjects()) if (!taken.contains(s.subjectId) && !s.isFull()) out.add(s);
        return out;
    }

    private void writeSubjects(List<Subject> subs) throws IOException {
        var sb = new StringBuilder("subject_id,name,credits,teacher,prereq_id,max_capacity,current_enrolled\n");
        for (var s: subs) {
            sb.append(String.join(",",
                s.subjectId, s.name, String.valueOf(s.credits), s.teacher,
                (s.prereqId==null?"":s.prereqId),
                String.valueOf(s.maxCapacity), String.valueOf(s.currentEnrolled)
            )).append("\n");
        }
        Files.writeString(subjectsCsv, sb.toString(), StandardCharsets.UTF_8);
    }

    private void appendEnrollment(Enrollment e) throws IOException {
        if (!Files.exists(enrollmentsCsv)) {
            Files.writeString(enrollmentsCsv,
              "student_id,subject_id,status,enrolled_at\n", StandardCharsets.UTF_8);
        }
        String line = String.join(",", e.studentId, e.subjectId, e.status, e.enrolledAt) + "\n";
        Files.writeString(enrollmentsCsv, line, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
    }

    public Result enroll(String studentId, String subjectId){
        var current = AuthManager.current();
        if (current == null) return Result.fail("กรุณาเข้าสู่ระบบ");
        if (AuthManager.isStudent() && !studentId.equals(current.studentId))
            return Result.fail("สิทธิ์ไม่ถูกต้อง: นักเรียนลงทะเบียนได้เฉพาะรหัสของตนเอง");

        var studentOpt = findStudent(studentId);
        var subjectOpt = findSubject(subjectId);
        if (studentOpt.isEmpty() || subjectOpt.isEmpty())
            return Result.fail("ไม่พบนักเรียนหรือรายวิชา");

        var student = studentOpt.get();
        var subject = subjectOpt.get();
        var allEnrs = allEnrollments();

        boolean dup = allEnrs.stream()
                .anyMatch(e -> e.studentId.equals(studentId) && e.subjectId.equals(subjectId));
        if (dup) return Result.fail("ลงวิชานี้แล้ว");

        EnrollmentRule capacityRule = (subject.maxCapacity == -1)
                ? new CapacityUncappedRule()
                : new CapacityCappedRule();

        var rules = List.of(
                new NonNegativeEnrolledRule(),
                new AgeRule(),
                new PrerequisitePassedRule(),
                capacityRule
        );

        var ctx = new RuleContext(student, subject, allEnrs, LocalDate.now());
        for (var r : rules) {
            var err = r.validate(ctx);
            if (err.isPresent()) return Result.fail(err.get());
        }

        try {
            Enrollment e = new Enrollment();
            e.studentId = studentId;
            e.subjectId = subjectId;
            e.status = "enrolled";
            e.enrolledAt = java.time.Instant.now().toString();
            appendEnrollment(e);

            var subs = allSubjects();
            for (var s: subs) if (s.subjectId.equals(subjectId)) { s.currentEnrolled += 1; break; }
            writeSubjects(subs);

            return Result.ok("ลงทะเบียนสำเร็จ");
        } catch (IOException io) {
            return Result.fail("บันทึกไฟล์ไม่สำเร็จ: " + io.getMessage());
        }
    }

    public List<Enrollment> enrollmentsOf(String studentId){
        List<Enrollment> all = allEnrollments();
        List<Enrollment> out = new ArrayList<>();
        for (Enrollment e : all) {
            if (studentId.equals(e.studentId)) out.add(e);
        }
        return out;
    }

    private void writeEnrollments(List<Enrollment> rows) throws IOException {
        StringBuilder sb = new StringBuilder("student_id,subject_id,status,enrolled_at\n");
        for (Enrollment e : rows){
            sb.append(String.join(",", e.studentId, e.subjectId, e.status, e.enrolledAt))
            .append("\n");
        }
        Files.writeString(enrollmentsCsv, sb.toString(), StandardCharsets.UTF_8);
    }

    public Result updateStatus(String studentId, String subjectId, String newStatus){
        if (!model.auth.AuthManager.isAdmin()) return Result.fail("เฉพาะแอดมินเท่านั้น");

        List<Enrollment> rows = allEnrollments();
        boolean found = false;
        for (Enrollment e : rows){
            if (studentId.equals(e.studentId) && subjectId.equals(e.subjectId)) {
                e.status = newStatus;
                found = true;
                break;
            }
        }
        if (!found) return Result.fail("ไม่พบการลงทะเบียน");

        try {
            writeEnrollments(rows);
            return Result.ok("อัปเดตสถานะเรียบร้อย");
        } catch (IOException io){
            return Result.fail("บันทึกไฟล์ไม่สำเร็จ: " + io.getMessage());
        }
    }

    public static class Result {
        public final boolean ok; public final String message;
        private Result(boolean ok, String msg){ this.ok=ok; this.message=msg; }
        public static Result ok(String m){ return new Result(true, m); }
        public static Result fail(String m){ return new Result(false, m); }
    }
}
