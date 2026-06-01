package com.menko.rh.presentation.advice;

import com.menko.rh.domain.exception.*;
import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import com.menko.rh.presentation.rest.dto.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleUserNotFound(UserNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(buildError(ex.getErrorCode(), ex.getMessage(), request)));
    }

    @ExceptionHandler(FilialeNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleFilialeNotFound(FilialeNotFoundException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(buildError(ex.getErrorCode(), ex.getMessage(), request)));
    }

    @ExceptionHandler(AuthenticationFailedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthFailed(AuthenticationFailedException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error(buildError(ex.getErrorCode(), ex.getMessage(), request)));
    }

    @ExceptionHandler(AccountLockedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccountLocked(AccountLockedException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.LOCKED).body(ApiResponse.error(buildError(ex.getErrorCode(), ex.getMessage(), request)));
    }

    @ExceptionHandler(AccountInactiveException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccountInactive(AccountInactiveException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error(buildError(ex.getErrorCode(), ex.getMessage(), request)));
    }

    @ExceptionHandler({TokenExpiredException.class, TokenRevokedException.class, TokenFamilyCompromisedException.class})
    public ResponseEntity<ApiResponse<Void>> handleTokenIssue(DomainException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error(buildError(ex.getErrorCode(), ex.getMessage(), request)));
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ApiResponse<Void>> handleUserAlreadyExists(UserAlreadyExistsException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.error(buildError(ex.getErrorCode(), ex.getMessage(), request)));
    }

    @ExceptionHandler(InvalidPasswordResetTokenException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidResetToken(InvalidPasswordResetTokenException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(buildError(ex.getErrorCode(), ex.getMessage(), request)));
    }

    @ExceptionHandler(PermissionDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handlePermissionDenied(PermissionDeniedException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error(buildError(ex.getErrorCode(), ex.getMessage(), request)));
    }

    @ExceptionHandler(MfaException.class)
    public ResponseEntity<ApiResponse<Void>> handleMfa(MfaException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(buildError(ex.getErrorCode(), ex.getMessage(), request)));
    }

    @ExceptionHandler({EmployeeNotFoundException.class, DepartmentNotFoundException.class,
                       PositionNotFoundException.class, EmergencyContactNotFoundException.class,
                       BankAccountNotFoundException.class, DocumentNotFoundException.class,
                       DocumentCategoryNotFoundException.class, SkillNotFoundException.class,
                       SkillCategoryNotFoundException.class, EmployeeSkillNotFoundException.class,
                       LeaveTypeNotFoundException.class, HolidayNotFoundException.class,
                       LeaveRequestNotFoundException.class, LeaveBalanceNotFoundException.class,
                       TimesheetNotFoundException.class, OvertimeRequestNotFoundException.class,
                       EvaluationTemplateNotFoundException.class, EvaluationNotFoundException.class,
                       ObjectiveNotFoundException.class, TrainingCatalogNotFoundException.class,
                       TrainingSessionNotFoundException.class, TrainingEnrollmentNotFoundException.class,
                       TrainingPlanNotFoundException.class, CertificationNotFoundException.class,
                       DisciplinaryTypeNotFoundException.class, DisciplinaryRecordNotFoundException.class,
                       DisciplinaryAttachmentNotFoundException.class,
                       JobPostingNotFoundException.class, CandidateNotFoundException.class,
                       InterviewNotFoundException.class, InterviewFeedbackNotFoundException.class,
                       InternshipNotFoundException.class, InternshipEvaluationNotFoundException.class,
                       NotificationNotFoundException.class, NotificationTemplateNotFoundException.class,
                       WebhookConfigNotFoundException.class, MedicalVisitNotFoundException.class,
                       WorkAccidentNotFoundException.class, SafetySheetNotFoundException.class,
                       ShiftTypeNotFoundException.class, WeeklyScheduleNotFoundException.class,
                       PayrollElementNotFoundException.class})
    public ResponseEntity<ApiResponse<Void>> handleNotFound(DomainException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(buildError(ex.getErrorCode(), ex.getMessage(), request)));
    }

    @ExceptionHandler({DocumentUploadException.class, DuplicateEmployeeNumberException.class,
                       InvalidContractException.class})
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(DomainException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(buildError(ex.getErrorCode(), ex.getMessage(), request)));
    }

    @ExceptionHandler({DuplicateSkillException.class, EnrollmentAlreadyExistsException.class,
                       DuplicateTrainingPlanException.class, EvaluationAlreadyCompletedException.class,
                       CandidateAlreadyHiredException.class, DuplicateInterviewFeedbackException.class,
                       DuplicateNotificationTemplateException.class, DuplicateShiftAssignmentException.class})
    public ResponseEntity<ApiResponse<Void>> handleConflict(DomainException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.error(buildError(ex.getErrorCode(), ex.getMessage(), request)));
    }

    @ExceptionHandler({InsufficientLeaveBalanceException.class, LeaveRequestOverlapException.class,
                       InvalidEvaluationStatusException.class, InvalidDisciplinaryStatusException.class,
                       TrainingSessionFullException.class, InvalidCandidateStatusException.class,
                       InvalidInternshipStatusException.class, InvalidScheduleStatusException.class})
    public ResponseEntity<ApiResponse<Void>> handleBusinessConstraint(DomainException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(ApiResponse.error(buildError(ex.getErrorCode(), ex.getMessage(), request)));
    }

    @ExceptionHandler(ReportGenerationException.class)
    public ResponseEntity<ApiResponse<Void>> handleReportGeneration(ReportGenerationException ex, HttpServletRequest request) {
        log.error("Erreur génération rapport : path={} error={}", request.getRequestURI(), ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error(buildError(ex.getErrorCode(), ex.getMessage(), request)));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error(buildError("PERMISSION_DENIED", "Accès refusé", request)));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<ErrorResponse.FieldError> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> ErrorResponse.FieldError.builder()
                        .field(fe.getField())
                        .message(fe.getDefaultMessage())
                        .rejectedValue(fe.getRejectedValue())
                        .build())
                .collect(Collectors.toList());

        ErrorResponse error = ErrorResponse.builder()
                .code("VALIDATION_ERROR")
                .message("Données invalides")
                .details(fieldErrors)
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .requestId(getRequestId())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(error));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotReadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(buildError("INVALID_REQUEST", "Corps de la requête invalide ou manquant", request)));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error(buildError("INVALID_PARAMETER", "Paramètre invalide : " + ex.getName(), request)));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneric(Exception ex, HttpServletRequest request) {
        log.error("Erreur inattendue : path={} error={}", request.getRequestURI(), ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error(buildError("INTERNAL_ERROR", "Une erreur interne s'est produite", request)));
    }

    private ErrorResponse buildError(String code, String message, HttpServletRequest request) {
        return ErrorResponse.builder()
                .code(code)
                .message(message)
                .timestamp(Instant.now())
                .path(request.getRequestURI())
                .requestId(getRequestId())
                .build();
    }

    private String getRequestId() {
        String id = MDC.get("requestId");
        return id != null ? id : UUID.randomUUID().toString();
    }
}
