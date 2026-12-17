package com.roma1453.ineawamasysforpaaus.repository;

import com.roma1453.ineawamasysforpaaus.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long>, JpaSpecificationExecutor<Student> {

    /** 根据学号查询 */
    Optional<Student> findByStudentNo(String studentNo);

    /** 判断学号是否存在 */
    boolean existsByStudentNo(String studentNo);

    /** 统计某学院的学生数量 */
    long countByDept(String dept);
}
