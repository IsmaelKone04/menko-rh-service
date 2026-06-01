package com.menko.rh.domain.exception;

import java.util.UUID;

public final class EvaluationTemplateNotFoundException extends DomainException {

    public EvaluationTemplateNotFoundException(UUID id) {
        super("EVALUATION_TEMPLATE_NOT_FOUND", "Modèle d'évaluation introuvable : " + id);
    }
}
