package com.example.course_management.utils;


import lombok.Builder;
import lombok.Data;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Data
@Builder
public final class DateTimeUtils {
    private static final String DEFAULT_PATTERN = "yyyy-MM-dd HH:mm:ss";
    private  static final DateTimeFormatter  FORMATTER = DateTimeFormatter.ofPattern(DEFAULT_PATTERN);

    public static Timestamp stringToTimestamp(String dateString) {

        if(dateString == null) {
            return null ;
        }

        try{
            LocalDateTime localDateTime = LocalDateTime.parse(dateString, FORMATTER);
            return Timestamp.valueOf(localDateTime);

        }catch (DateTimeParseException e) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid date format :"+dateString+ " Expected Format :"+DEFAULT_PATTERN);
        }
    }

    public static String timestampToString(Timestamp timestamp) {
        if(timestamp == null) {
            return null;
        }
        return timestamp.toLocalDateTime().format(FORMATTER);
    }




}
