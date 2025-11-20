package com.example.aidemo.tools;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Component
@Slf4j
public class DateTimeTools {

    @Tool(description = "获取当前日期，格式：yyyy-MM-dd")
    public String currentDate() {
        log.info("currentDate被调用了");
        return LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }

    @Tool(description = "获取当前日期时间，格式：yyyy-MM-dd HH:mm:ss")
    public String currentDateTime() {
        log.info("currentDateTime被调用了");
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    @Tool(description = "计算两个日期的间隔天数")
    public int daysBetween(String start, String end) {
        log.info("daysBetween被调用了");
        var s = LocalDate.parse(start);
        var e = LocalDate.parse(end);
        return (int) java.time.temporal.ChronoUnit.DAYS.between(s, e);
    }
}
