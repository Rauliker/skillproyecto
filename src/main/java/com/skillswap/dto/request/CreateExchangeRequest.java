package com.skillswap.dto.request;

import jakarta.validation.constraints.NotNull;

public record CreateExchangeRequest(
        @NotNull Long receiverId,
        @NotNull Long offeredSkillId,
        @NotNull Long requestedSkillId,
        String message
) {}
