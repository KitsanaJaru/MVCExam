package model.rules;

import java.util.Optional;

public class PrerequisitePassedRule implements EnrollmentRule {
    @Override public Optional<String> validate(RuleContext ctx) {
        String pre = ctx.subject.prereqId;
        if (pre == null || pre.isBlank()) return Optional.empty();
        boolean passed = ctx.allEnrollments.stream()
              .anyMatch(e -> e.studentId.equals(ctx.student.studentId)
                          && e.subjectId.equals(pre)
                          && "passed".equalsIgnoreCase(e.status));
        return passed ? Optional.empty() : Optional.of("ยังไม่ผ่านรายวิชาบังคับก่อน");
    }
}
