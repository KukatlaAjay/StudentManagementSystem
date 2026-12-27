
package com.training.student;

import java.util.List;
import java.util.Optional;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import com.training.student.config.AppConfigB;
import com.training.student.model.Student;
import com.training.student.service.StudentService;

public class Main {

    public static void main(String[] args) {

        // Create Spring IoC Container
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext();

        // Activate Option B profile
        context.getEnvironment().setActiveProfiles("optionB");

        // Register component scanning configuration
        context.register(AppConfigB.class);

        // Initialize Spring Container
        context.refresh();

        try (context) {

            // Get StudentService bean from Spring
            StudentService service =
                    context.getBean(StudentService.class);

            System.out.println("===== STUDENT MANAGEMENT SYSTEM =====");

            // Add Students
            System.out.println("\n--- Adding Students ---");

            service.registerStudent(
                    "Ajay Kumar", "ajay@gmail.com", "Java", 22);

            service.registerStudent(
                    "Rahul Sharma", "rahul@gmail.com", "Python", 23);

            service.registerStudent(
                    "Priya Reddy", "priya@gmail.com", "Angular", 21);

            // Display All Students
            System.out.println("\n--- All Students ---");

            List<Student> students = service.getAllStudents();
            students.forEach(System.out::println);

            // Search Existing Student
            System.out.println("\n--- Search Student with ID 1 ---");

            Optional<Student> foundStudent =
                    service.findStudentById(1);

            if (foundStudent.isPresent()) {
                System.out.println(foundStudent.get());
            } else {
                System.out.println("Student not found.");
            }

            // Search Non-existing Student
            System.out.println("\n--- Search Student with ID 99 ---");

            Optional<Student> missingStudent =
                    service.findStudentById(99);

            if (missingStudent.isPresent()) {
                System.out.println(missingStudent.get());
            } else {
                System.out.println("Student not found.");
            }

            // Update Student
            System.out.println("\n--- Updating Student ---");

            Student updatedStudent = new Student(
                    1,
                    "Ajay Kumar",
                    "ajay@gmail.com",
                    "Spring Framework",
                    22
            );

            service.updateStudent(updatedStudent);

            System.out.println("Student updated successfully.");

            // Display After Update
            System.out.println("\n--- Students After Update ---");

            service.getAllStudents().forEach(System.out::println);

            // Delete Student
            System.out.println("\n--- Deleting Student ID 2 ---");

            boolean deleted = service.deleteStudent(2);

            if (deleted) {
                System.out.println("Student deleted successfully.");
            } else {
                System.out.println("Student not found.");
            }

            // Final Student List
            System.out.println("\n--- Final Student List ---");

            service.getAllStudents().forEach(System.out::println);

            // Test Validation
            System.out.println("\n--- Testing Validation ---");

            try {
                service.registerStudent(
                        "A", "invalid-email", "Java", 15);
            } catch (IllegalArgumentException e) {
                System.out.println(
                        "Validation Error: " + e.getMessage());
            }

            System.out.println("\n===== APPLICATION COMPLETED =====");
        }
    }
}
