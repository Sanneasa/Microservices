package com.example.course_management.controllers;
import com.example.course_management.dto.request.CourseRequest;
import com.example.course_management.dto.request.CourseUpdateStatusRequest;
import com.example.course_management.dto.response.ApiResponse;
import com.example.course_management.dto.response.CourseResponse;
import com.example.course_management.entRepo.CourseEntity;
import com.example.course_management.entRepo.CourseRepository;
import com.example.course_management.services.CourseService;
import com.example.course_management.services.impl.ListAllPagination;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;


@RestController
@RequestMapping("/api/v1/course")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final CourseRepository courseRepository;

    @PostMapping
    public ResponseEntity<ApiResponse<CourseResponse>> createCourse(@Valid @RequestBody CourseRequest courseRequest) {

        CourseResponse course = courseService.createCourse(courseRequest);
        ApiResponse<CourseResponse> response = new ApiResponse<>();
        response.setCode(201);
        response.setMessage("Create course has been successfully..");
        response.setPayload(course);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{course_Id}")
    public  ResponseEntity<ApiResponse<CourseEntity>> findCourseById(@Valid @PathVariable("course_Id") Integer id){

        CourseEntity course = courseService.findCourseById(id);
        ApiResponse<CourseEntity> response = new ApiResponse<>();
        response.setCode(200);
        response.setMessage("Find course by Id successfully..");
        response.setPayload(course);

        return new ResponseEntity<>(response,HttpStatus.OK);


    }

    @PutMapping("/{course_Id}")
    public ResponseEntity<ApiResponse<CourseEntity>> updateCourseById(@Valid @PathVariable("course_Id") Integer id,@RequestBody CourseRequest courseRequest) {

        CourseEntity course = courseService.updateCourseById(id,courseRequest);
        ApiResponse<CourseEntity> response = new ApiResponse<>();
        response.setMessage("Update course by Id successfully.. ");
        response.setCode(200);
        response.setPayload(course);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PutMapping("/{course_Id}/status")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourseByStatus(@Valid @PathVariable("course_Id")Integer id, @RequestBody CourseUpdateStatusRequest courseRequest){

        CourseResponse course = courseService.updateCourseStatus(id,courseRequest);
        ApiResponse< CourseResponse> response = new ApiResponse<>();
        response.setMessage("Update course status has been successfully...");
        response.setCode(200);
        response.setTimestamp(LocalDateTime.now());
        response.setPayload(course);

        return new ResponseEntity<>(response, HttpStatus.OK);

    }

    @DeleteMapping("/{course_Id}")
    public ResponseEntity<ApiResponse<String>>  deleteCourseById(@Valid @PathVariable("course_Id")Integer id ) {

       String course =courseService.deleteCourseById(id);
       ApiResponse<String> response = new ApiResponse<>();
        response.setMessage("Deleted course has been successfully...");
        response.setCode(200);
        response.setTimestamp(LocalDateTime.now());
        response.setPayload(course);

        return new ResponseEntity<>(response,HttpStatus.OK);
    }


    @GetMapping()
    public  ResponseEntity<ApiResponse<ListAllPagination>> getCourseByTimeRange(
            @RequestParam(required = false) String createdAtStart,
            @RequestParam(required = false) String createdAtEnd,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "DESC") String sortDirection) {

        ListAllPagination allPagination = courseService.findCoursesBySpecification(createdAtStart, createdAtEnd,page,size,sortDirection);
        ApiResponse<ListAllPagination> response = new ApiResponse<>();
        response.setMessage("Retriever course has been successfully...");
        response.setCode(200);
        response.setTimestamp(LocalDateTime.now());
        response.setPayload(allPagination);

        return  new ResponseEntity<>(response,HttpStatus.OK);
    }
}
