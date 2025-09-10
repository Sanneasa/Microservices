package com.example.course_management.entRepo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<CourseEntity,Integer> , JpaSpecificationExecutor<CourseEntity> {


    Optional<CourseEntity> findCourseEntitiesById(Integer id);

}
