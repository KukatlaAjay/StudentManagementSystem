package com.training.student_management_backend.repository;




import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.training.student_management_backend.entity.Student;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

}
