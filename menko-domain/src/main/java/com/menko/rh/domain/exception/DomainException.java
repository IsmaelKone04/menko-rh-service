package com.menko.rh.domain.exception;

public abstract sealed class DomainException extends RuntimeException
        permits UserNotFoundException,
                AuthenticationFailedException,
                AccountLockedException,
                AccountInactiveException,
                TokenExpiredException,
                TokenRevokedException,
                TokenFamilyCompromisedException,
                FilialeNotFoundException,
                UserAlreadyExistsException,
                InvalidPasswordResetTokenException,
                MfaException,
                PermissionDeniedException,
                EmployeeNotFoundException,
                DepartmentNotFoundException,
                PositionNotFoundException,
                DuplicateEmployeeNumberException,
                InvalidContractException,
                EmergencyContactNotFoundException,
                BankAccountNotFoundException,
                DocumentNotFoundException,
                DocumentCategoryNotFoundException,
                DocumentUploadException,
                SkillNotFoundException,
                SkillCategoryNotFoundException,
                EmployeeSkillNotFoundException,
                DuplicateSkillException,
                LeaveTypeNotFoundException,
                LeaveRequestNotFoundException,
                LeaveBalanceNotFoundException,
                InsufficientLeaveBalanceException,
                LeaveRequestOverlapException,
                TimesheetNotFoundException,
                OvertimeRequestNotFoundException,
                HolidayNotFoundException,
                EvaluationTemplateNotFoundException,
                EvaluationNotFoundException,
                ObjectiveNotFoundException,
                EvaluationAlreadyCompletedException,
                InvalidEvaluationStatusException,
                TrainingCatalogNotFoundException,
                TrainingSessionNotFoundException,
                TrainingEnrollmentNotFoundException,
                TrainingPlanNotFoundException,
                CertificationNotFoundException,
                TrainingSessionFullException,
                EnrollmentAlreadyExistsException,
                DuplicateTrainingPlanException,
                DisciplinaryTypeNotFoundException,
                DisciplinaryRecordNotFoundException,
                DisciplinaryAttachmentNotFoundException,
                InvalidDisciplinaryStatusException,
                JobPostingNotFoundException,
                CandidateNotFoundException,
                InterviewNotFoundException,
                InterviewFeedbackNotFoundException,
                InternshipNotFoundException,
                InternshipEvaluationNotFoundException,
                CandidateAlreadyHiredException,
                InvalidCandidateStatusException,
                InvalidInternshipStatusException,
                DuplicateInterviewFeedbackException,
                NotificationNotFoundException,
                NotificationTemplateNotFoundException,
                WebhookConfigNotFoundException,
                MedicalVisitNotFoundException,
                WorkAccidentNotFoundException,
                SafetySheetNotFoundException,
                ShiftTypeNotFoundException,
                WeeklyScheduleNotFoundException,
                InvalidScheduleStatusException,
                DuplicateNotificationTemplateException,
                DuplicateShiftAssignmentException,
                ReportGenerationException,
                PayrollElementNotFoundException {

    private final String errorCode;

    protected DomainException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    protected DomainException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
