package com.menko.rh.domain.port.in;

import com.menko.rh.domain.model.*;
import com.menko.rh.domain.valueobject.PagedResult;

import java.time.LocalDate;
import java.util.UUID;

public interface InternshipUseCase {

    record CreateInternshipCommand(
            UUID filialeId,
            UUID departmentId,
            String studentFirstName,
            String studentLastName,
            String studentEmail,
            String studentPhone,
            String school,
            String schoolTutor,
            UUID companyTutorId,
            String subject,
            LocalDate startDate,
            LocalDate endDate,
            UUID createdBy,
            String residenceAddress,
            String nationality,
            LocalDate dateOfBirth,
            GenderType gender,
            String qualification,
            String contractReference,
            java.math.BigDecimal stipend,
            String observations) {}

    record UpdateInternshipCommand(
            String studentPhone,
            String studentEmail,
            String school,
            String schoolTutor,
            UUID companyTutorId,
            String subject,
            LocalDate startDate,
            LocalDate endDate,
            String residenceAddress,
            String nationality,
            LocalDate dateOfBirth,
            GenderType gender,
            String qualification,
            java.math.BigDecimal stipend,
            String observations) {}

    record EvaluateInternshipCommand(
            UUID internshipId,
            UUID evaluatorId,
            LocalDate evaluationDate,
            int technicalRating,
            int professionalRating,
            int overallRating,
            String strengths,
            String improvements,
            String comments,
            InternshipRecommendation recommendation) {}

    record InternshipFilter(
            UUID departmentId,
            InternshipStatus status,
            UUID companyTutorId) {}

    InternshipAgreement createInternship(CreateInternshipCommand command);
    InternshipAgreement updateInternship(UUID id, UUID filialeId, UpdateInternshipCommand command);
    InternshipAgreement activate(UUID id, UUID filialeId);
    InternshipAgreement complete(UUID id, UUID filialeId);
    InternshipAgreement cancel(UUID id, UUID filialeId);
    InternshipAgreement convertToEmployee(UUID id, UUID filialeId, UUID employeeId);
    InternshipAgreement getById(UUID id, UUID filialeId);
    PagedResult<InternshipAgreement> listByFiliale(UUID filialeId, InternshipFilter filter, int page, int size);
    InternshipEvaluation evaluate(EvaluateInternshipCommand command);
    java.util.List<InternshipEvaluation> getEvaluations(UUID internshipId, UUID filialeId);
}
