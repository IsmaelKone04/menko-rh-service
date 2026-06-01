package com.menko.rh.domain.port.out;

import com.menko.rh.domain.model.InternshipAgreement;
import com.menko.rh.domain.model.InternshipEvaluation;
import com.menko.rh.domain.model.InternshipStatus;
import com.menko.rh.domain.valueobject.PagedResult;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InternshipRepository {

    InternshipAgreement save(InternshipAgreement internship);
    Optional<InternshipAgreement> findById(UUID id);
    Optional<InternshipAgreement> findByIdAndFilialeId(UUID id, UUID filialeId);
    PagedResult<InternshipAgreement> findByFilialeId(UUID filialeId, UUID departmentId,
                                                      InternshipStatus status, UUID companyTutorId,
                                                      int page, int size);

    InternshipEvaluation saveEvaluation(InternshipEvaluation evaluation);
    List<InternshipEvaluation> findEvaluationsByInternshipId(UUID internshipId);
    Optional<InternshipEvaluation> findEvaluationById(UUID id);
}
