package model.rules;

import model.Student;
import model.Subject;
import model.Enrollment;

import java.time.LocalDate;
import java.util.List;

public class RuleContext {
    public final Student student;
    public final Subject subject;
    public final List<Enrollment> allEnrollments;
    public final LocalDate now;

    public RuleContext(Student student, Subject subject, List<Enrollment> allEnrollments, LocalDate now) {
        this.student = student;
        this.subject = subject;
        this.allEnrollments = allEnrollments;
        this.now = now;
    }
}
