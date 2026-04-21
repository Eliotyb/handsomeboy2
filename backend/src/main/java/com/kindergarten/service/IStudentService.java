package com.kindergarten.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.kindergarten.entity.Student;

import java.util.Map;

public interface IStudentService extends IService<Student> {

    Page<Student> selectStudentPage(Page<Student> page, String keyword, String filter);

    Map<String, Object> getDashboardStats();
}
