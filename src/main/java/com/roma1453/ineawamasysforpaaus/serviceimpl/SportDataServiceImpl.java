package com.roma1453.ineawamasysforpaaus.serviceimpl;

import com.roma1453.ineawamasysforpaaus.common.exception.CustomException;
import com.roma1453.ineawamasysforpaaus.common.result.ResultCode;
import com.roma1453.ineawamasysforpaaus.entity.FitnessTest;
import com.roma1453.ineawamasysforpaaus.entity.SportRecord;
import com.roma1453.ineawamasysforpaaus.repository.FitnessTestRepository;
import com.roma1453.ineawamasysforpaaus.repository.SportRecordRepository;
import com.roma1453.ineawamasysforpaaus.serviceface.SportDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SportDataServiceImpl implements SportDataService {

    private final SportRecordRepository sportRecordRepository;
    private final FitnessTestRepository fitnessTestRepository;

    /* ========== 运动记录 ========== */

    @Override
    public Page<SportRecord> pageRecords(Long studentId, LocalDate startDate, LocalDate endDate, Integer pageNum, Integer pageSize) {
        // 简单分页查询，复杂条件使用 Specification 编写（类似 StudentServiceImpl）
        return sportRecordRepository.findAll(PageRequest.of(pageNum - 1, pageSize));
    }

    @Override
    public SportRecord getRecordById(Long id) {
        return sportRecordRepository.findById(id)
                .orElseThrow(() -> new CustomException(ResultCode.SPORT_RECORD_NOT_FOUND));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createRecord(SportRecord record) {
        // 业务校验：运动时长/负荷不能为负数等
        if (record.getDuration() != null && record.getDuration() < 0) {
            throw new CustomException(ResultCode.PARAM_VALIDATE_FAILED, "运动时长不能为负数");
        }
        sportRecordRepository.save(record);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchCreateRecords(List<SportRecord> records) {
        if (records != null && !records.isEmpty()) {
            sportRecordRepository.saveAll(records);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRecord(Long id) {
        sportRecordRepository.deleteById(id);
    }

    /* ========== 体测成绩 ========== */

    @Override
    public Page<FitnessTest> pageFitnessTests(Long studentId, String semester, Integer pageNum, Integer pageSize) {
        return fitnessTestRepository.findAll(PageRequest.of(pageNum - 1, pageSize));
    }

    @Override
    public FitnessTest getFitnessTestById(Long id) {
        return fitnessTestRepository.findById(id)
                .orElseThrow(() -> new CustomException(ResultCode.FITNESS_TEST_NOT_FOUND));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createFitnessTest(FitnessTest fitnessTest) {
        // 提前校验：该学生该学期是否已有成绩
        FitnessTest exist = fitnessTestRepository.findByStudentIdAndSemester(
                fitnessTest.getStudentId(), fitnessTest.getSemester());
        if (exist != null) {
            throw new CustomException(ResultCode.DATA_ALREADY_EXISTS, "该学生本学期的体测成绩已录入，请勿重复添加");
        }
        fitnessTestRepository.save(fitnessTest);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFitnessTest(Long id) {
        fitnessTestRepository.deleteById(id);
    }
}
