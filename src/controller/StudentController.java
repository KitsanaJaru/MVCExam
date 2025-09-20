package controller;

import model.Student;
import java.util.Optional;

public class StudentController extends EnrollmentController {
    public Optional<Student> find(String studentId){ return findStudent(studentId); }
}
