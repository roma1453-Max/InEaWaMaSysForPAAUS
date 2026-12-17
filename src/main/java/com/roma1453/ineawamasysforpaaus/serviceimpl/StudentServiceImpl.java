package com.roma1453.ineawamasysforpaaus.serviceimpl;

import com.roma1453.ineawamasysforpaaus.common.exception.CustomException;
import com.roma1453.ineawamasysforpaaus.common.result.ResultCode;
import com.roma1453.ineawamasysforpaaus.dto.req.StudentQueryReq;
import com.roma1453.ineawamasysforpaaus.entity.Student;
import com.roma1453.ineawamasysforpaaus.repository.StudentRepository;
import com.roma1453.ineawamasysforpaaus.serviceface.StudentService;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    @Override
    public Page<Student> page(StudentQueryReq req) {
        // 分页与排序 (按创建时间倒序)
        Pageable pageable = PageRequest.of(req.getPageNum() - 1, req.getPageSize(), Sort.by(Sort.Direction.DESC, "createTime"));

        // 动态条件查询 (JPA Specification)
        Specification<Student> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (StringUtils.hasText(req.getKeyword())) {
                // 姓名或学号模糊查询
                Predicate nameLike = cb.like(root.get("name"), "%" + req.getKeyword() + "%");
                Predicate noLike = cb.like(root.get("studentNo"), "%" + req.getKeyword() + "%");
                predicates.add(cb.or(nameLike, noLike));
            }
            if (StringUtils.hasText(req.getDept())) {
                predicates.add(cb.equal(root.get("dept"), req.getDept()));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return studentRepository.findAll(spec, pageable);
    }

    @Override
    public Student getById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new CustomException(ResultCode.STUDENT_NOT_FOUND));
    }

    @Override
    public Student getByStudentNo(String studentNo) {
        return studentRepository.findByStudentNo(studentNo)
                .orElseThrow(() -> new CustomException(ResultCode.STUDENT_NOT_FOUND));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(Student student) {
        if (studentRepository.existsByStudentNo(student.getStudentNo())) {
            throw new CustomException(ResultCode.STUDENT_NO_DUPLICATE);
        }
        studentRepository.save(student);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, Student student) {
        Student exist = getById(id);

        // 若修改了学号，需校验新学号是否被占用
        if (!exist.getStudentNo().equals(student.getStudentNo())
                && studentRepository.existsByStudentNo(student.getStudentNo())) {
            throw new CustomException(ResultCode.STUDENT_NO_DUPLICATE);
        }

        student.setId(id); // 确保更新的是原记录
        studentRepository.save(student);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        if (!studentRepository.existsById(id)) {
            throw new CustomException(ResultCode.STUDENT_NOT_FOUND);
        }
        studentRepository.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(List<Long> ids) {
        if (ids != null && !ids.isEmpty()) {
            studentRepository.deleteAllById(ids);
        }
    }
}
