package com.roma1453.ineawamasysforpaaus.repository;

import com.roma1453.ineawamasysforpaaus.entity.SportRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SportRecordRepository extends JpaRepository<SportRecord, Long> {

    /** 查询某学生的所有运动记录（按时间倒序） */
    List<SportRecord> findByStudentIdOrderBySportDateDesc(Long studentId);

    /** 查询某学生在指定时间段内的运动记录 */
    List<SportRecord> findByStudentIdAndSportDateBetween(Long studentId, LocalDate startDate, LocalDate endDate);

    /** 获取某学生最后一次运动的日期（预警引擎计算“连续未锻炼”时使用） */
    SportRecord findFirstByStudentIdOrderBySportDateDesc(Long studentId);

    /** 统计某学生在指定时间段内的运动总次数（预警引擎计算“运动频率”时使用） */
    long countByStudentIdAndSportDateBetween(Long studentId, LocalDate startDate, LocalDate endDate);
}
