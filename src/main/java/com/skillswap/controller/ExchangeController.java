package com.skillswap.controller;

import com.skillswap.dto.request.CreateExchangeRequest;
import com.skillswap.dto.response.ExchangeResponse;
import com.skillswap.service.ExchangeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/exchanges")
@RequiredArgsConstructor
public class ExchangeController {
    private final ExchangeService exchangeService;

    @PostMapping
    public ResponseEntity<ExchangeResponse> create(@Valid @RequestBody CreateExchangeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(exchangeService.create(request));
    }
    @GetMapping public List<ExchangeResponse> all() { return exchangeService.all(); }
    @GetMapping("/{id}") public ExchangeResponse get(@PathVariable Long id) { return exchangeService.get(id); }
    @GetMapping("/received") public List<ExchangeResponse> received() { return exchangeService.received(); }
    @GetMapping("/sent") public List<ExchangeResponse> sent() { return exchangeService.sent(); }
    @PatchMapping("/{id}/accept") public ExchangeResponse accept(@PathVariable Long id) { return exchangeService.accept(id); }
    @PatchMapping("/{id}/reject") public ExchangeResponse reject(@PathVariable Long id) { return exchangeService.reject(id); }
    @PatchMapping("/{id}/complete") public ExchangeResponse complete(@PathVariable Long id) { return exchangeService.complete(id); }
    @PatchMapping("/{id}/cancel") public ExchangeResponse cancel(@PathVariable Long id) { return exchangeService.cancel(id); }
}
