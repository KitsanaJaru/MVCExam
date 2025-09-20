package model.rules;

import java.util.Optional;

public class CapacityCappedRule implements EnrollmentRule {
    @Override public Optional<String> validate(RuleContext ctx) {
        int max = ctx.subject.maxCapacity;
        int cur = ctx.subject.currentEnrolled;
        if (max == -1) return Optional.empty();
        if (cur > max) return Optional.of("จำนวนคนปัจจุบันเกินจำนวนสูงสุด (ข้อมูลผิด)");
        return cur < max ? Optional.empty() : Optional.of("ที่นั่งเต็ม");
    }
}
