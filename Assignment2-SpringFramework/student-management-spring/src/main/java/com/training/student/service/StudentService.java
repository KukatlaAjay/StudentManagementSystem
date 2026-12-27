
package com.training.student.service;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import com.training.student.model.Student;
import com.training.student.repository.StudentRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentService {

    private final StudentRepository repository;

    private final AtomicInteger idGenerator = new AtomicInteger(1);

    // Constructor Injection
    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    // Add Student
    public Student registerStudent(String fullName, String email,
                                   String course, int age) {

        validateStudent(fullName, email, course, age);

        boolean emailExists = repository.findAll().stream()
                .anyMatch(student ->
                        student.getEmail().equalsIgnoreCase(email.trim()));

        if (emailExists) {
            throw new IllegalArgumentException(
                    "Email address is already registered.");
        }

        Student student = new Student(
                idGenerator.getAndIncrement(),
                fullName.trim(),
                email.trim(),
                course.trim(),
                age
        );

        return repository.save(student);
    }

    // Display All Students
    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    // Search Student
    public Optional<Student> findStudentById(int id) {
        return repository.findById(id);
    }

    // Update Student
    public Student updateStudent(Student updatedStudent) {

        validateStudent(
                updatedStudent.getFullName(),
                updatedStudent.getEmail(),
                updatedStudent.getCourse(),
                updatedStudent.getAge()
        );

        Student existing = repository.findById(updatedStudent.getId())
                .orElseThrow(() ->
                        new NoSuchElementException("Student not found."));

        boolean emailExists = repository.findAll().stream()
                .anyMatch(student ->
                        student.getId() != updatedStudent.getId()
                        && student.getEmail().equalsIgnoreCase(
                                updatedStudent.getEmail().trim()));

        if (emailExists) {
            throw new IllegalArgumentException(
                    "Email address is already registered.");
        }

        repository.update(updatedStudent);

        return updatedStudent;
    }

    // Delete Student
    public boolean deleteStudent(int id) {
        return repository.deleteById(id);
    }

    // Input Validation
    private void validateStudent(String fullName, String email,
                                 String course, int age) {

        if (fullName == null || fullName.trim().length() < 2) {
            throw new IllegalArgumentException(
                    "Name must contain at least 2 characters.");
        }

        if (email == null ||
                !email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException(
                    "Enter a valid email address.");
        }

        if (course == null || course.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Course is required.");
        }

        if (age < 16 || age > 100) {
            throw new IllegalArgumentException(
                    "Age must be between 16 and 100.");
        }
    }
}
