package com.roma1453.ineawamasysforpaaus.serviceface;

import com.roma1453.ineawamasysforpaaus.entity.FitnessTest;
import com.roma1453.ineawamasysforpaaus.entity.SportRecord;
import org.springframework.data.domain.Page;

import java.time.LocalDate;
import java.util.List;

public interface SportDataService {
    // 运动记录
    Page<SportRecord> pageRecords(Long studentId, LocalDate startDate, LocalDate endDate, Integer pageNum, Integer pageSize);
    SportRecord getRecordById(Long id);
    void createRecord(SportRecord record);
    void batchCreateRecords(List<SportRecord> records);
    void deleteRecord(Long id);

    // 体测成绩
    Page<FitnessTest> pageFitnessTests(Long studentId, String semester, Integer pageNum, Integer pageSize);
    FitnessTest getFitnessTestById(Long id);
    void createFitnessTest(FitnessTest fitnessTest);
    void deleteFitnessTest(Long id);
}
