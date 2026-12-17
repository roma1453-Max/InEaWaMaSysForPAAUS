package com.roma1453.ineawamasysforpaaus.repository;

import com.roma1453.ineawamasysforpaaus.entity.FitnessTest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FitnessTestRepository extends JpaRepository<FitnessTest, Long> {

    /** 查询某学生的所有体测成绩（按学期倒序） */
    List<FitnessTest> findByStudentIdOrderBySemesterDesc(Long studentId);

    /** 查询某学生指定学期的体测成绩 */
    FitnessTest findByStudentIdAndSemester(Long studentId, String semester);
}
