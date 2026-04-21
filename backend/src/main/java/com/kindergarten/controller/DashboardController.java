package com.kindergarten.controller;

import com.kindergarten.common.core.domain.AjaxResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @GetMapping("/stats")
    public AjaxResult getStats() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalStudents", 328);
        stats.put("studentGrowth", 2.4);
        stats.put("attendanceRate", 96.5);
        stats.put("totalTeachers", 42);

        return AjaxResult.success(stats);
    }
}
