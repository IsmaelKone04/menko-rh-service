package com.menko.rh.presentation.rest.controller;

import com.menko.rh.presentation.rest.dto.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/webhooks")
@Tag(name = "Webhooks", description = "Catalogue des événements disponibles pour les webhooks")
@SecurityRequirement(name = "bearerAuth")
public class EventCatalogController {

    private static final List<EventEntry> EVENTS = List.of(
        new EventEntry("employee.created",          "Personnel",     "Un employé a été créé"),
        new EventEntry("employee.updated",          "Personnel",     "Les informations d'un employé ont été modifiées"),
        new EventEntry("employee.status.changed",   "Personnel",     "Le statut d'un employé a changé (suspension, congé, licenciement…)"),
        new EventEntry("employee.terminated",       "Personnel",     "Le contrat d'un employé a pris fin"),
        new EventEntry("leave.requested",           "Congés",        "Une demande de congé a été soumise"),
        new EventEntry("leave.approved",            "Congés",        "Une demande de congé a été approuvée"),
        new EventEntry("leave.rejected",            "Congés",        "Une demande de congé a été refusée"),
        new EventEntry("leave.cancelled",           "Congés",        "Une demande de congé a été annulée"),
        new EventEntry("document.uploaded",         "Documents",     "Un document RH a été téléversé"),
        new EventEntry("evaluation.created",        "Évaluations",   "Une évaluation a été créée"),
        new EventEntry("evaluation.submitted",      "Évaluations",   "Une évaluation a été soumise"),
        new EventEntry("evaluation.completed",      "Évaluations",   "Une évaluation a été finalisée"),
        new EventEntry("objective.created",         "Évaluations",   "Un objectif SMART a été créé"),
        new EventEntry("objective.updated",         "Évaluations",   "Un objectif SMART a été mis à jour"),
        new EventEntry("payroll.element.created",   "Paie",          "Un élément variable de paie a été ajouté"),
        new EventEntry("payroll.element.updated",   "Paie",          "Un élément variable de paie a été modifié"),
        new EventEntry("payroll.element.deleted",   "Paie",          "Un élément variable de paie a été supprimé"),
        new EventEntry("job.posting.created",       "Recrutement",   "Une offre d'emploi a été publiée"),
        new EventEntry("job.posting.closed",        "Recrutement",   "Une offre d'emploi a été clôturée"),
        new EventEntry("candidate.hired",           "Recrutement",   "Un candidat a été embauché"),
        new EventEntry("internship.started",        "Stages",        "Un stage a démarré"),
        new EventEntry("internship.completed",      "Stages",        "Un stage s'est terminé"),
        new EventEntry("internship.converted",      "Stages",        "Un stagiaire a été converti en employé"),
        new EventEntry("disciplinary.record.created", "Discipline",  "Un dossier disciplinaire a été ouvert"),
        new EventEntry("medical.visit.scheduled",   "Santé & Sécu",  "Une visite médicale a été planifiée"),
        new EventEntry("notification.sent",         "Notifications", "Une notification a été émise"),
        new EventEntry("webhook.delivery.failed",   "Webhooks",      "La livraison d'un webhook a échoué après tous les essais")
    );

    @GetMapping("/events")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'ADMIN_RH')")
    @Operation(summary = "Catalogue de tous les types d'événements disponibles pour les abonnements webhook")
    public ResponseEntity<ApiResponse<List<EventEntry>>> listEvents() {
        return ResponseEntity.ok(ApiResponse.ok(EVENTS));
    }

    public record EventEntry(String eventType, String category, String description) {}
}
