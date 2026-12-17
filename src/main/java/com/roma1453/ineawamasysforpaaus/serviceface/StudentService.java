package com.roma1453.ineawamasysforpaaus.serviceface;

import com.roma1453.ineawamasysforpaaus.dto.req.StudentQueryReq;
import com.roma1453.ineawamasysforpaaus.entity.Student;
import org.springframework.data.domain.Page;

import java.util.List;

public interface StudentService {
    Page<Student> page(StudentQueryReq req);
    Student getById(Long id);
    Student getByStudentNo(String studentNo);
    void create(Student student);
    void update(Long id, Student student);
    void delete(Long id);
    void batchDelete(List<Long> ids);
}
