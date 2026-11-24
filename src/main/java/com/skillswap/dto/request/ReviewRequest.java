package com.skillswap.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ReviewRequest(
        @NotNull Long exchangeId,
        @NotNull Long reviewedUserId,
        @NotNull @Min(1) @Max(5) Integer rating,
        String comment
) {}
