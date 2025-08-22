package com.tr.qm.api;

public record QuotaRequest(
    String username,
    String service,   // optional
    String period,    // e.g., "month"
    String from,      // ISO date
    String to,        // ISO date
    Long byteQuota    // optional
) {}