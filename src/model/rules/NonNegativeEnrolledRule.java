package model.rules;

import java.util.Optional;

public class NonNegativeEnrolledRule implements EnrollmentRule {
    @Override public Optional<String> validate(RuleContext ctx) {
        return ctx.subject.currentEnrolled >= 0 ? Optional.empty()
                : Optional.of("จำนวนคนที่ลงทะเบียนในวิชานี้ต้อง ≥ 0");
    }
}