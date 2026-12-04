package in.ac.iiitb.erp.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;
import com.fasterxml.jackson.annotation.JsonFormat;

public record ClassSlot(
        String courseCode,
        String courseName,
        DayOfWeek day,
        @JsonFormat(pattern = "HH:mm") LocalTime startTime,
        @JsonFormat(pattern = "HH:mm") LocalTime endTime,
        String room,
        String building,
        boolean clash) {}
