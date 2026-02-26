package com.csye6225.reactive_web_service.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import com.csye6225.reactive_web_service.model.Course;

public interface CourseRepository extends JpaRepository<Course, UUID> {

    Optional<Course> findByDepartmentCodeAndNumber(String departmentCode, String number);

    List<Course> findAllByOrderByDepartmentCodeAscNumberAsc();
}
