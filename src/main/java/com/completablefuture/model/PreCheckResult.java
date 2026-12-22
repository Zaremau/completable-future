package com.completablefuture.model;


public record PreCheckResult(
        boolean clientActive,
        boolean fraudPassed,
        boolean withinLimit,
        long elapsedTimeMs
) {
    public boolean isApproved() {
        return clientActive && fraudPassed && withinLimit;
    }
}