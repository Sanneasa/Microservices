package com.example.course_management.entRepo;
import jakarta.persistence.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import java.math.BigDecimal;
import java.sql.Timestamp;

@Data
@Entity
@Table(name = "course")
public class CourseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String title;

    private String  description;

    private BigDecimal price;

    private Timestamp createdAt;

    private Timestamp  endTime;

    private boolean  enabled;
}
