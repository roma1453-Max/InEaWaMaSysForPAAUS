package com.roma1453.ineawamasysforpaaus.repository;

import com.roma1453.ineawamasysforpaaus.entity.WarningRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface WarningRecordRepository extends JpaRepository<WarningRecord, Long>, JpaSpecificationExecutor<WarningRecord> {

    /** 查询某学生的预警记录 */
    List<WarningRecord> findByStudentId(Long studentId);

    /** 查询某状态的预警记录（如：待处置） */
    long countByStatus(Integer status);

    /** 查询某时间之后的预警数量（用于统计“今日新增”） */
    long countByCreateTimeAfter(LocalDateTime time);

    /** 查询某学生某规则最近的一条预警记录（防止重复触发预警） */
    WarningRecord findFirstByStudentIdAndRuleIdOrderByWarningTimeDesc(Long studentId, Long ruleId);

    /** 使用 JPQL 统计各预警规则的触发次数（用于大屏饼图） */
    @Query("SELECT r.ruleId, COUNT(r) FROM WarningRecord r GROUP BY r.ruleId")
    List<Object[]> countGroupByRule();

    /** 使用原生 SQL 统计各学院的预警人数（用于大屏柱状图排名） */
    @Query(value = "SELECT s.dept, COUNT(DISTINCT w.student_id) FROM warning_record w " +
            "JOIN student s ON w.student_id = s.id " +
            "GROUP BY s.dept ORDER BY COUNT(DISTINCT w.student_id) DESC LIMIT :top", nativeQuery = true)
    List<Object[]> countGroupByDept(@Param("top") Integer top);

    /** 统计某时间段内每天的预警数量（用于大屏折线趋势图） */
    @Query(value = "SELECT DATE(w.warning_time) as date, COUNT(*) as count FROM warning_record w " +
            "WHERE w.warning_time BETWEEN :start AND :end GROUP BY DATE(w.warning_time)", nativeQuery = true)
    List<Object[]> countTrendByDay(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
}
