package com.menko.rh.domain.exception;

public final class TokenFamilyCompromisedException extends DomainException {

    public TokenFamilyCompromisedException() {
        super("TOKEN_FAMILY_COMPROMISED",
              "Activité suspecte détectée. Toutes vos sessions ont été révoquées par mesure de sécurité.");
    }
}
