package com.training.student.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.training.student.repository.InMemoryStudentRepository;
import com.training.student.repository.StudentRepository;
import com.training.student.service.StudentService;

@Configuration
@Profile("optionA")
public class AppConfig {

    @Bean
    public StudentRepository studentRepository() {
        return new InMemoryStudentRepository();
    }

    @Bean
    public StudentService studentService(StudentRepository repository) {
        return new StudentService(repository);
    }
}