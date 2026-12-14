package com.dadok.report;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;

public interface ReportRepository extends JpaRepository<Report, Long> {

    boolean existsByReporterIdAndTargetTypeAndTargetId(Long reporterId, Report.TargetType targetType, Long targetId);

    long countByTargetTypeAndTargetId(Report.TargetType targetType, Long targetId);

    // 회원 탈퇴: 내가 한 신고
    @Modifying
    @Query("delete from Report r where r.reporter.id = :userId")
    void deleteAllByReporterId(@Param("userId") Long userId);

    // 회원 탈퇴: 내 글에 달린 신고
    @Modifying
    @Query("delete from Report r where r.targetType = :type and r.targetId in :ids")
    void deleteAllByTarget(@Param("type") Report.TargetType type, @Param("ids") Collection<Long> ids);
}
