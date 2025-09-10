package com.example.course_management.dto.mapper;

import com.example.course_management.dto.request.CourseRequest;
import com.example.course_management.dto.response.CourseResponse;
import com.example.course_management.entRepo.CourseEntity;
import org.mapstruct.Mapper;


@Mapper(componentModel = "spring")
public interface CourseMapper {

    CourseResponse courseEntitytoCourseResponse(CourseEntity course);



    CourseEntity courseRequestToCourseEntity(CourseRequest courseRequest);

}
