package com.roma1453.ineawamasysforpaaus.controller;

import com.roma1453.ineawamasysforpaaus.common.result.Result;
import com.roma1453.ineawamasysforpaaus.dto.req.StudentQueryReq;
import com.roma1453.ineawamasysforpaaus.entity.Student;
import com.roma1453.ineawamasysforpaaus.serviceface.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生信息管理接口
 */
@RestController
@RequestMapping("/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    /**
     * 分页查询学生列表
     */
    @GetMapping
    public Result<Page<Student>> page(@Valid StudentQueryReq req) {
        return Result.success(studentService.page(req));
    }

    /**
     * 根据 ID 查询学生详情
     */
    @GetMapping("/{id}")
    public Result<Student> getById(@PathVariable Long id) {
        return Result.success(studentService.getById(id));
    }

    /**
     * 根据学号查询学生
     */
    @GetMapping("/by-no/{studentNo}")
    public Result<Student> getByStudentNo(@PathVariable String studentNo) {
        return Result.success(studentService.getByStudentNo(studentNo));
    }

    /**
     * 新增学生
     */
    @PostMapping
    public Result<Void> create(@RequestBody @Valid Student student) {
        studentService.create(student);
        return Result.success();
    }

    /**
     * 更新学生信息
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Valid Student student) {
        studentService.update(id, student);
        return Result.success();
    }

    /**
     * 删除学生
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        studentService.delete(id);
        return Result.success();
    }

    /**
     * 批量删除学生
     */
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@RequestBody List<Long> ids) {
        studentService.batchDelete(ids);
        return Result.success();
    }
}
