package com.roma1453.ineawamasysforpaaus.repository;

import com.roma1453.ineawamasysforpaaus.entity.WarningDisposal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WarningDisposalRepository extends JpaRepository<WarningDisposal, Long> {

    /** 根据预警记录 ID 查询处置历史（按时间倒序） */
    List<WarningDisposal> findByRecordId(Long recordId);
}
