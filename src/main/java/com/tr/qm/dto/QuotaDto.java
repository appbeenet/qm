package com.tr.qm.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public final class QuotaDto {
    public record QuotaRequest(
        String username, String service, String period, String from, String to, Long byteQuota
    ) {}

    public record QuotaResponse(
        Control control, Reply reply, Object config
    ) {
        public static record Control(
            @JsonProperty("Quota-Remaining") Long quotaRemaining,
            @JsonProperty("UsedBytes") Long usedBytes
        ) {}

        public static record Reply(
            @JsonProperty("Reply-Message") String replyMessage
        ) {}
    }
}