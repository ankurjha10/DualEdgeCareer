package com.dualedge.career.dto.response;

import com.dualedge.career.entity.AcademicRecord;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AcademicRecordResponse(
        UUID id,
        UUID studentId,
        String academicLevel,
        String schoolName,
        String boardName,
        Integer passingYear,
        Integer totalMarks,
        Integer obtainedMarks,
        BigDecimal percentage,
        Instant createdAt
) {

    public static AcademicRecordResponse from(AcademicRecord record) {
        return new AcademicRecordResponse(
                record.getId(),
                record.getStudent() != null ? record.getStudent().getId() : null,
                record.getAcademicLevel(),
                record.getSchoolName(),
                record.getBoardName(),
                record.getPassingYear(),
                record.getTotalMarks(),
                record.getObtainedMarks(),
                record.getPercentage(),
                record.getCreatedAt()
        );
    }
}
