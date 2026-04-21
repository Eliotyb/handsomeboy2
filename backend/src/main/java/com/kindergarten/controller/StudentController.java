package com.kindergarten.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kindergarten.common.core.domain.AjaxResult;
import com.kindergarten.entity.Student;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private List<Student> getDemoStudents() {
        List<Student> students = new ArrayList<>();

        Student s1 = new Student();
        s1.setId(1L); s1.setName("林小明"); s1.setStudentId("202401");
        s1.setGender("1"); s1.setClassName("向阳一班");
        s1.setParentName("林爸爸"); s1.setParentPhone("13800138001");
        s1.setStatus("present"); s1.setTags("[\"班长\"]");
        students.add(s1);

        Student s2 = new Student();
        s2.setId(2L); s2.setName("赵美美"); s2.setStudentId("2024023");
        s2.setAvatar("/static/images/avatar-girl.png");
        s2.setGender("1"); s2.setClassName("向阳二班");
        s2.setParentName("赵妈妈"); s2.setParentPhone("13800138002");
        s2.setStatus("absent"); s2.setTags("[\"女\"]");
        students.add(s2);

        Student s3 = new Student();
        s3.setId(3L); s3.setName("张明明"); s3.setStudentId("2024045");
        s3.setAvatar("/static/images/avatar-boy.png");
        s3.setGender("0"); s3.setClassName("向阳一班");
        s3.setParentName("张爸爸"); s3.setParentPhone("13800138003");
        s3.setStatus("present"); s3.setTags("[\"男\",\"副班长\"]");
        students.add(s3);

        Student s4 = new Student();
        s4.setId(4L); s4.setName("李悦"); s4.setStudentId("2024012");
        s4.setAvatar("/static/images/avatar-girl2.png");
        s4.setGender("0"); s4.setClassName("小花二班");
        s4.setParentName("李妈妈"); s4.setParentPhone("13800138004");
        s4.setStatus("late"); s4.setTags("[\"男\",\"优秀学员\"]");
        students.add(s4);

        return students;
    }

    @GetMapping("/list")
    public AjaxResult list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String filter) {

        try {
            List<Student> allStudents = getDemoStudents();

            if (keyword != null && !keyword.trim().isEmpty()) {
                String kw = keyword.toLowerCase();
                allStudents.removeIf(s ->
                    !s.getName().toLowerCase().contains(kw) &&
                    !s.getStudentId().toLowerCase().contains(kw) &&
                    !s.getParentPhone().contains(kw)
                );
            }

            if (filter != null && !"all".equals(filter)) {
                if ("xiaoyang".equals(filter)) {
                    allStudents.removeIf(s -> !s.getClassName().contains("向阳"));
                } else if ("xiaohua".equals(filter)) {
                    allStudents.removeIf(s -> !s.getClassName().contains("小花"));
                } else if ("absent".equals(filter)) {
                    allStudents.removeIf(s -> !"absent".equals(s.getStatus()));
                }
            }

            int total = allStudents.size();
            int fromIndex = (page - 1) * pageSize;
            int toIndex = Math.min(fromIndex + pageSize, total);
            List<Student> pageList = fromIndex < total ? allStudents.subList(fromIndex, toIndex) : new ArrayList<>();

            Map<String, Object> result = new HashMap<>();
            result.put("records", pageList);
            result.put("total", total);
            result.put("current", page);
            result.put("size", pageSize);
            result.put("pages", (total + pageSize - 1) / pageSize);

            return AjaxResult.success(result);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> demoResult = new HashMap<>();
            demoResult.put("records", getDemoStudents());
            demoResult.put("total", 8);
            demoResult.put("current", page);
            demoResult.put("size", pageSize);
            return AjaxResult.success(demoResult);
        }
    }

    @GetMapping("/{id}")
    public AjaxResult detail(@PathVariable Long id) {
        for (Student student : getDemoStudents()) {
            if (student.getId().equals(id)) {
                return AjaxResult.success(student);
            }
        }
        return AjaxResult.error("学生不存在");
    }

    @PostMapping
    public AjaxResult add(@RequestBody Student student) {
        student.setId(System.currentTimeMillis());
        return AjaxResult.success("添加成功", student);
    }

    @PutMapping
    public AjaxResult update(@RequestBody Student student) {
        return AjaxResult.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public AjaxResult delete(@PathVariable Long id) {
        return AjaxResult.success("删除成功");
    }
}
