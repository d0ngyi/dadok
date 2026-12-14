package com.dadok.report;

// 프론트 → 서버 : 신고 { targetType: NOTE|REVIEW, targetId, reason: SPAM|ABUSE|SPOILER|OTHER }
public record ReportRequestDTO(Report.TargetType targetType, Long targetId, Report.Reason reason) {
}
