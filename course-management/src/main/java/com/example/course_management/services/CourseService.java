package com.example.course_management.services;
import com.example.course_management.dto.request.CourseRequest;
import com.example.course_management.dto.request.CourseUpdateStatusRequest;
import com.example.course_management.dto.response.CourseResponse;
import com.example.course_management.entRepo.CourseEntity;
import com.example.course_management.services.impl.ListAllPagination;


public interface CourseService {

    CourseResponse createCourse(CourseRequest courseRequest);

    CourseEntity findCourseById(Integer id);

    CourseEntity updateCourseById(Integer id, CourseRequest courseRequest);

    CourseResponse updateCourseStatus(Integer id, CourseUpdateStatusRequest request);

     String  deleteCourseById(Integer id) ;

    ListAllPagination findCoursesBySpecification(
            String createdAtStart,
            String createdAtEnd,
            int page,
            int size,
            String sortDirection
    );


}
