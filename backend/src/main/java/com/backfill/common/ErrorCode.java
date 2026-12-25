package com.backfill.common;

import org.springframework.http.HttpStatus;

/** Stable identifiers clients can rely on; they are returned in the "code" field of every error. */
public enum ErrorCode {
    VALIDATION_FAILED(HttpStatus.BAD_REQUEST),
    UNAUTHENTICATED(HttpStatus.UNAUTHORIZED),
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED),
    FORBIDDEN(HttpStatus.FORBIDDEN),
    NOT_FOUND(HttpStatus.NOT_FOUND),
    REQUEST_REJECTED(HttpStatus.BAD_REQUEST),
    CONFLICT(HttpStatus.CONFLICT),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR),

    REGISTRATION_DISABLED(HttpStatus.FORBIDDEN),
    EMAIL_TAKEN(HttpStatus.CONFLICT),
    SLOT_TAKEN(HttpStatus.CONFLICT),
    PATIENT_OVERLAP(HttpStatus.CONFLICT),
    SLOT_IN_PAST(HttpStatus.UNPROCESSABLE_CONTENT),
    SLOT_NOT_BOOKABLE(HttpStatus.UNPROCESSABLE_CONTENT),
    TREATMENT_NOT_OFFERED(HttpStatus.UNPROCESSABLE_CONTENT),
    APPOINTMENT_NOT_CANCELLABLE(HttpStatus.CONFLICT),
    APPOINTMENT_NOT_MARKABLE(HttpStatus.CONFLICT),
    TIME_OFF_CONFLICT(HttpStatus.CONFLICT);

    private final HttpStatus status;

    ErrorCode(HttpStatus status) {
        this.status = status;
    }

    public HttpStatus status() {
        return status;
    }
}
