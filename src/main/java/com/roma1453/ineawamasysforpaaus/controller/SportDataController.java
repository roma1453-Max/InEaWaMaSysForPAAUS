package com.roma1453.ineawamasysforpaaus.controller;

import com.roma1453.ineawamasysforpaaus.common.result.Result;
import com.roma1453.ineawamasysforpaaus.entity.FitnessTest;
import com.roma1453.ineawamasysforpaaus.entity.SportRecord;
import com.roma1453.ineawamasysforpaaus.serviceface.SportDataService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 运动数据管理接口（运动记录 + 体测成绩）
 */
@RestController
@RequestMapping("/sport-data")
@RequiredArgsConstructor
public class SportDataController {

    private final SportDataService sportDataService;

    /* ========== 运动记录 ========== */

    /**
     * 分页查询运动记录
     */
    @GetMapping("/records")
    public Result<Page<SportRecord>> pageRecords(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(
                sportDataService.pageRecords(studentId, startDate, endDate, pageNum, pageSize));
    }

    /**
     * 根据 ID 查询运动记录
     */
    @GetMapping("/records/{id}")
    public Result<SportRecord> getRecordById(@PathVariable Long id) {
        return Result.success(sportDataService.getRecordById(id));
    }

    /**
     * 新增运动记录
     */
    @PostMapping("/records")
    public Result<Void> createRecord(@RequestBody @Valid SportRecord record) {
        sportDataService.createRecord(record);
        return Result.success();
    }

    /**
     * 批量导入运动记录
     */
    @PostMapping("/records/batch")
    public Result<Void> batchCreateRecords(@RequestBody @Valid List<SportRecord> records) {
        sportDataService.batchCreateRecords(records);
        return Result.success();
    }

    /**
     * 删除运动记录
     */
    @DeleteMapping("/records/{id}")
    public Result<Void> deleteRecord(@PathVariable Long id) {
        sportDataService.deleteRecord(id);
        return Result.success();
    }

    /* ========== 体测成绩 ========== */

    /**
     * 分页查询体测成绩
     */
    @GetMapping("/fitness-tests")
    public Result<Page<FitnessTest>> pageFitnessTests(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) String semester,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return Result.success(
                sportDataService.pageFitnessTests(studentId, semester, pageNum, pageSize));
    }

    /**
     * 根据 ID 查询体测成绩
     */
    @GetMapping("/fitness-tests/{id}")
    public Result<FitnessTest> getFitnessTestById(@PathVariable Long id) {
        return Result.success(sportDataService.getFitnessTestById(id));
    }

    /**
     * 新增体测成绩
     */
    @PostMapping("/fitness-tests")
    public Result<Void> createFitnessTest(@RequestBody @Valid FitnessTest fitnessTest) {
        sportDataService.createFitnessTest(fitnessTest);
        return Result.success();
    }

    /**
     * 删除体测成绩
     */
    @DeleteMapping("/fitness-tests/{id}")
    public Result<Void> deleteFitnessTest(@PathVariable Long id) {
        sportDataService.deleteFitnessTest(id);
        return Result.success();
    }
}
