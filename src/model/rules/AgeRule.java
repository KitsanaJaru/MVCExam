package model.rules;

import model.Student;
import java.time.LocalDate;
import java.time.Period;
import java.util.Optional;

public class AgeRule implements EnrollmentRule {
    @Override public Optional<String> validate(RuleContext ctx) {
        Student s = ctx.student;
        try {
            LocalDate dob = LocalDate.parse(s.birthdate);
            int age = Period.between(dob, ctx.now).getYears();
            return age >= 15 ? Optional.empty() : Optional.of("นักเรียนต้องมีอายุอย่างน้อย 15 ปี");
        } catch (Exception e) {
            return Optional.of("รูปแบบวันเกิดไม่ถูกต้อง (YYYY-MM-DD)");
        }
    }
}
