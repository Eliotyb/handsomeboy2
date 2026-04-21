package com.kindergarten.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kindergarten.entity.Student;
import com.kindergarten.mapper.StudentMapper;
import com.kindergarten.service.IStudentService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements IStudentService {

    @Override
    public Page<Student> selectStudentPage(Page<Student> page, String keyword, String filter) {
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w
                .like(Student::getName, keyword)
                .or().like(Student::getStudentId, keyword)
                .or().like(Student::getParentPhone, keyword)
            );
        }

        if (filter != null && !"all".equals(filter)) {
            if ("xiaoyang".equals(filter)) {
                wrapper.like(Student::getClassName, "向阳");
            } else if ("xiaohua".equals(filter)) {
                wrapper.like(Student::getClassName, "小花");
            } else if ("absent".equals(filter)) {
                wrapper.eq(Student::getStatus, "absent");
            }
        }

        wrapper.orderByDesc(Student::getCreateTime);
        return this.page(page, wrapper);
    }

    @Override
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        long totalStudents = this.count(new LambdaQueryWrapper<>());
        long presentToday = this.count(new LambdaQueryWrapper<Student>().eq(Student::getStatus, "present"));

        stats.put("totalStudents", totalStudents);
        stats.put("studentGrowth", 2.4);
        stats.put("attendanceRate", totalStudents > 0 ? Math.round((double) presentToday / totalStudents * 1000) / 10.0 : 0);
        stats.put("totalTeachers", 42);

        return stats;
    }
}
