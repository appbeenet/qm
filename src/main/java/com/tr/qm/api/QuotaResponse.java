package com.tr.qm.api;

import com.fasterxml.jackson.annotation.JsonProperty;

public record QuotaResponse(
    Control control,
    Reply reply,
    Object config
) {
    public static record Control(
        @JsonProperty("Quota-Remaining") Long quotaRemaining,
        @JsonProperty("UsedBytes") Long usedBytes
    ) {}

    public static record Reply(
        @JsonProperty("Reply-Message") String replyMessage
    ) {}
}