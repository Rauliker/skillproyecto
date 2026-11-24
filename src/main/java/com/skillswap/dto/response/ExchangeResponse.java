package com.skillswap.dto.response;

import com.skillswap.entity.Exchange;
import com.skillswap.entity.ExchangeStatus;
import java.time.LocalDateTime;

public record ExchangeResponse(
        Long id, UserResponse requester, UserResponse receiver,
        SkillResponse offeredSkill, SkillResponse requestedSkill,
        String message, ExchangeStatus status, LocalDateTime createdAt, LocalDateTime updatedAt) {
    public static ExchangeResponse from(Exchange exchange) {
        return new ExchangeResponse(exchange.getId(), UserResponse.basic(exchange.getRequester()),
                UserResponse.basic(exchange.getReceiver()), SkillResponse.from(exchange.getOfferedSkill()),
                SkillResponse.from(exchange.getRequestedSkill()), exchange.getMessage(),
                exchange.getStatus(), exchange.getCreatedAt(), exchange.getUpdatedAt());
    }
}
