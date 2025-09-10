package com.example.course_management.services.impl;

import com.example.course_management.dto.mapper.CourseMapper;
import com.example.course_management.dto.request.CourseRequest;
import com.example.course_management.dto.request.CourseUpdateStatusRequest;
import com.example.course_management.dto.response.CourseResponse;
import com.example.course_management.entRepo.*;
import com.example.course_management.producers.CoursePublisher;
import com.example.course_management.services.CourseService;;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.Optional;


@Slf4j
@RequiredArgsConstructor
@Service
public class CourseServiceImpl  implements CourseService {

    private final CourseRepository courseRepository;
    private final CourseMapper courseMapper;
    private final CoursePublisher coursePublisher;

    @Override
    public CourseResponse createCourse(CourseRequest courseRequest) {

        // Transfer DTO to  Domain Model
        CourseEntity course =  courseMapper.courseRequestToCourseEntity(courseRequest);

        // Transfer Domain to Dto
        course = courseRepository.save(course);
        coursePublisher.coursePublisher("CREATED",course);
        return  courseMapper.courseEntitytoCourseResponse(course);
    }

    @Override
    public CourseEntity findCourseById(Integer id) {
        Optional<CourseEntity> course = courseRepository.findCourseEntitiesById(id);
        if(course.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Course Id not been found :");
        }
        return  courseRepository.findCourseEntitiesById(id).get();
    }

    @Override
    public CourseEntity updateCourseById(Integer id, CourseRequest courseRequest) {

        Specification<CourseEntity> spc = (root, query,cb) ->
                cb.equal(root.get("id"),id);
        CourseEntity course = courseRepository.findOne(spc)
                .orElseThrow(
                        ()-> new ResponseStatusException(HttpStatus.NOT_FOUND)
                );
        if(courseRequest.getTitle() != null) {
            course.setTitle(courseRequest.getTitle());
        }
        if(courseRequest.getDescription()  != null) {
            course.setDescription(courseRequest.getDescription());
        }
        if(courseRequest.getPrice()  != null) {
            course.setPrice(courseRequest.getPrice());
        }
        if(courseRequest.getCreatedAt() !=null) {
            course.setCreatedAt(courseRequest.getCreatedAt());
        }

        coursePublisher.coursePublisher("UPDATED",course);

        return courseRepository.save(course);
    }


    @Transactional
    @Override
    public CourseResponse updateCourseStatus(Integer id, CourseUpdateStatusRequest courseRequest) {

        CourseEntity course = courseRepository.findCourseEntitiesById(id)
                .orElseThrow(
                        ()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found")
                );

        course.setEnabled(courseRequest.isEnabled());
        courseRepository.save(course);
        return  courseMapper.courseEntitytoCourseResponse(course)  ;

    }

    @Override
    public String deleteCourseById(Integer id) {

        CourseEntity course = courseRepository.findCourseEntitiesById(id)
                .orElseThrow(
                        ()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"Course Id not found")
                );

       courseRepository.delete(course);
       coursePublisher.coursePublisher("DELETED",course);

       return "Deleted with" +id +" successfully..";
    }

    @Override
    public ListAllPagination findCoursesBySpecification(
            String createdAtStart,
            String createdAtEnd,
            int page,
            int size,
            String sortDirection) {
        page = Math.max(page , 0);
        Sort.Direction direction = Sort.Direction.fromString(sortDirection);
        PageRequest pageable = PageRequest.of(page, size);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

//        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        if (Objects.isNull(createdAtStart)){
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime oneDayBefore = now.minusDays(1);
            createdAtStart = oneDayBefore.format(formatter);
        }
        if (Objects.isNull(createdAtEnd)){
            LocalDateTime now = LocalDateTime.now();
            createdAtEnd  = now.format(formatter);
        }

        // Parse string to LocalDateTime
        LocalDateTime start = LocalDateTime.parse(createdAtStart, formatter);
        Timestamp timestampStart = Timestamp.valueOf(start);

        LocalDateTime end = LocalDateTime.parse(createdAtEnd, formatter);
        Timestamp timestampEnd= Timestamp.valueOf(end);

        CourseSpecification spec = new CourseSpecification(timestampStart, timestampEnd);

        Page<CourseEntity> pageResult = courseRepository.findAll(spec, pageable);

        return  toListAllPagination(pageResult);

    }
    public ListAllPagination toListAllPagination(Page<CourseEntity> page) {
        ListAllPagination result = new ListAllPagination();
        result.setCourseEntities(page.getContent());
        result.setTotalPage(page.getTotalPages());
        result.setTotalSize(page.getTotalElements());
        return result;
    }

}



