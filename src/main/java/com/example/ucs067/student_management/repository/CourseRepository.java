package com.example.ucs067.student_management.repository;

import com.example.ucs067.student_management.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Integer> {
}
