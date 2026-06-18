package com.menko.rh.infrastructure.persistence.adapter;

import com.menko.rh.domain.model.*;
import com.menko.rh.domain.port.out.InternshipRepository;
import com.menko.rh.domain.valueobject.PagedResult;
import com.menko.rh.infrastructure.persistence.entity.InternshipAgreementJpaEntity;
import com.menko.rh.infrastructure.persistence.entity.InternshipEvaluationJpaEntity;
import com.menko.rh.infrastructure.persistence.repository.InternshipAgreementJpaRepository;
import com.menko.rh.infrastructure.persistence.repository.InternshipEvaluationJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class InternshipRepositoryAdapter implements InternshipRepository {

    private final InternshipAgreementJpaRepository  agreementJpaRepository;
    private final InternshipEvaluationJpaRepository evaluationJpaRepository;

    @Override
    public InternshipAgreement save(InternshipAgreement internship) {
        return toDomain(agreementJpaRepository.save(toEntity(internship)));
    }

    @Override
    public Optional<InternshipAgreement> findById(UUID id) {
        return agreementJpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<InternshipAgreement> findByIdAndFilialeId(UUID id, UUID filialeId) {
        return agreementJpaRepository.findByIdAndFilialeId(id, filialeId).map(this::toDomain);
    }

    @Override
    public PagedResult<InternshipAgreement> findByFilialeId(UUID filialeId, UUID departmentId,
                                                             InternshipStatus status, UUID companyTutorId,
                                                             int page, int size) {
        Page<InternshipAgreementJpaEntity> result = agreementJpaRepository.findByFiliale(
                filialeId, departmentId, status, companyTutorId, PageRequest.of(page, size));
        return new PagedResult<>(
                result.getContent().stream().map(this::toDomain).toList(),
                result.getTotalElements(),
                result.getTotalPages(),
                page, size);
    }

    @Override
    public InternshipEvaluation saveEvaluation(InternshipEvaluation evaluation) {
        return evalToDomain(evaluationJpaRepository.save(evalToEntity(evaluation)));
    }

    @Override
    public List<InternshipEvaluation> findEvaluationsByInternshipId(UUID internshipId) {
        return evaluationJpaRepository
                .findByInternshipIdOrderByEvaluationDateDesc(internshipId)
                .stream().map(this::evalToDomain).toList();
    }

    @Override
    public Optional<InternshipEvaluation> findEvaluationById(UUID id) {
        return evaluationJpaRepository.findById(id).map(this::evalToDomain);
    }

    private InternshipAgreement toDomain(InternshipAgreementJpaEntity e) {
        return InternshipAgreement.builder()
                .id(e.getId())
                .filialeId(e.getFilialeId())
                .departmentId(e.getDepartmentId())
                .studentFirstName(e.getStudentFirstName())
                .studentLastName(e.getStudentLastName())
                .studentEmail(e.getStudentEmail())
                .studentPhone(e.getStudentPhone())
                .school(e.getSchool())
                .schoolTutor(e.getSchoolTutor())
                .companyTutorId(e.getCompanyTutorId())
                .subject(e.getSubject())
                .startDate(e.getStartDate())
                .endDate(e.getEndDate())
                .status(e.getStatus())
                .convertedEmployeeId(e.getConvertedEmployeeId())
                .createdBy(e.getCreatedBy())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .residenceAddress(e.getResidenceAddress())
                .nationality(e.getNationality())
                .dateOfBirth(e.getDateOfBirth())
                .gender(e.getGender())
                .qualification(e.getQualification())
                .contractReference(e.getContractReference())
                .stipend(e.getStipend())
                .observations(e.getObservations())
                .build();
    }

    private InternshipAgreementJpaEntity toEntity(InternshipAgreement i) {
        return InternshipAgreementJpaEntity.builder()
                .id(i.getId())
                .filialeId(i.getFilialeId())
                .departmentId(i.getDepartmentId())
                .studentFirstName(i.getStudentFirstName())
                .studentLastName(i.getStudentLastName())
                .studentEmail(i.getStudentEmail())
                .studentPhone(i.getStudentPhone())
                .school(i.getSchool())
                .schoolTutor(i.getSchoolTutor())
                .companyTutorId(i.getCompanyTutorId())
                .subject(i.getSubject())
                .startDate(i.getStartDate())
                .endDate(i.getEndDate())
                .status(i.getStatus())
                .convertedEmployeeId(i.getConvertedEmployeeId())
                .createdBy(i.getCreatedBy())
                .residenceAddress(i.getResidenceAddress())
                .nationality(i.getNationality())
                .dateOfBirth(i.getDateOfBirth())
                .gender(i.getGender())
                .qualification(i.getQualification())
                .contractReference(i.getContractReference())
                .stipend(i.getStipend())
                .observations(i.getObservations())
                .build();
    }

    private InternshipEvaluation evalToDomain(InternshipEvaluationJpaEntity e) {
        return InternshipEvaluation.builder()
                .id(e.getId())
                .internshipId(e.getInternshipId())
                .evaluatorId(e.getEvaluatorId())
                .evaluationDate(e.getEvaluationDate())
                .technicalRating(e.getTechnicalRating())
                .professionalRating(e.getProfessionalRating())
                .overallRating(e.getOverallRating())
                .strengths(e.getStrengths())
                .improvements(e.getImprovements())
                .comments(e.getComments())
                .recommendation(e.getRecommendation())
                .createdAt(e.getCreatedAt())
                .build();
    }

    private InternshipEvaluationJpaEntity evalToEntity(InternshipEvaluation ev) {
        return InternshipEvaluationJpaEntity.builder()
                .id(ev.getId())
                .internshipId(ev.getInternshipId())
                .evaluatorId(ev.getEvaluatorId())
                .evaluationDate(ev.getEvaluationDate())
                .technicalRating(ev.getTechnicalRating())
                .professionalRating(ev.getProfessionalRating())
                .overallRating(ev.getOverallRating())
                .strengths(ev.getStrengths())
                .improvements(ev.getImprovements())
                .comments(ev.getComments())
                .recommendation(ev.getRecommendation())
                .build();
    }
}
