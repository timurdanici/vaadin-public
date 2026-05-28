package com.example.model.enums;


import com.vaadin.flow.data.binder.ValidationResult;

public enum BugStatus {
    OPEN,
    IN_PROGRESS,
    TESTING,
    DONE;


    public ValidationResult validateTransition(
            BugStatus newStatus,
            boolean isManager,
            boolean hasIncompleteTasks
    ) {

        if (newStatus == DONE && hasIncompleteTasks) {
            return ValidationResult.error(
                    "Cannot set to DONE: all tasks must be completed"
            );
        }

        if (isManager) {
            return ValidationResult.ok();
        }

        if (this != newStatus) {

            if (this == DONE && newStatus == OPEN) {
                return ValidationResult.error(
                        "Only manager can re-open DONE bug"
                );
            }

            if (this == TESTING && newStatus == OPEN) {
                return ValidationResult.error(
                        "Only manager can return to OPEN from TESTING"
                );
            }

            if (this == OPEN && newStatus == DONE) {
                return ValidationResult.error(
                        "Only manager can skip directly to DONE"
                );
            }
        }

        return ValidationResult.ok();
    }
}