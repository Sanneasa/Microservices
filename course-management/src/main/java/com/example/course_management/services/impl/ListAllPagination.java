package com.example.course_management.services.impl;
import com.example.course_management.entRepo.CourseEntity;
import lombok.Data;
import java.util.List;

@Data
public class ListAllPagination {
    private List<CourseEntity> courseEntities;
    private int totalPage;
    private long totalSize;

}
