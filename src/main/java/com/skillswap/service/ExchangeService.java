package com.skillswap.service;

import com.skillswap.dto.request.CreateExchangeRequest;
import com.skillswap.dto.response.ExchangeResponse;
import com.skillswap.entity.*;
import com.skillswap.exception.BusinessException;
import com.skillswap.exception.ResourceNotFoundException;
import com.skillswap.repository.ExchangeRepository;
import com.skillswap.repository.SkillRepository;
import com.skillswap.repository.UserRepository;
import com.skillswap.repository.UserSkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExchangeService {
    private final ExchangeRepository exchangeRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;
    private final AuthService authService;

    @Transactional
    public ExchangeResponse create(CreateExchangeRequest request) {
        User requester = authService.getAuthenticatedUser();
        if (requester.getId().equals(request.receiverId()))
            throw new BusinessException("No puedes enviarte una solicitud a ti mismo");
        User receiver = userRepository.findById(request.receiverId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario receptor no encontrado"));
        Skill offered = skillRepository.findById(request.offeredSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Habilidad ofrecida no encontrada"));
        Skill requested = skillRepository.findById(request.requestedSkillId())
                .orElseThrow(() -> new ResourceNotFoundException("Habilidad solicitada no encontrada"));
        validateUserSkill(requester, offered, SkillType.OFFER);
        validateUserSkill(requester, requested, SkillType.WANT);
        validateUserSkill(receiver, offered, SkillType.WANT);
        validateUserSkill(receiver, requested, SkillType.OFFER);
        if (exchangeRepository.existsByRequesterAndReceiverAndOfferedSkillAndRequestedSkillAndStatus(
                requester, receiver, offered, requested, ExchangeStatus.PENDING))
            throw new BusinessException("Ya existe una solicitud pendiente duplicada");
        Exchange exchange = new Exchange();
        exchange.setRequester(requester); exchange.setReceiver(receiver);
        exchange.setOfferedSkill(offered); exchange.setRequestedSkill(requested);
        exchange.setMessage(request.message()); exchange.setStatus(ExchangeStatus.PENDING);
        return ExchangeResponse.from(exchangeRepository.save(exchange));
    }
    private void validateUserSkill(User user, Skill skill, SkillType type) {
        if (!userSkillRepository.existsByUserAndSkillAndType(user, skill, type))
            throw new BusinessException("Las habilidades no son compatibles para esta solicitud");
    }
    public List<ExchangeResponse> all() {
        User user = authService.getAuthenticatedUser();
        return exchangeRepository.findParticipating(user).stream().map(ExchangeResponse::from).toList();
    }
    public ExchangeResponse get(Long id) {
        Exchange exchange = participantExchange(id);
        return ExchangeResponse.from(exchange);
    }
    public List<ExchangeResponse> received() {
        User user = authService.getAuthenticatedUser();
        return exchangeRepository.findByReceiver(user).stream().map(ExchangeResponse::from).toList();
    }
    public List<ExchangeResponse> sent() {
        User user = authService.getAuthenticatedUser();
        return exchangeRepository.findByRequester(user).stream().map(ExchangeResponse::from).toList();
    }
    @Transactional
    public ExchangeResponse accept(Long id) {
        Exchange exchange = participantExchange(id);
        requireReceiver(exchange);
        requireStatus(exchange, ExchangeStatus.PENDING);
        exchange.setStatus(ExchangeStatus.ACCEPTED);
        return ExchangeResponse.from(update(exchange));
    }
    @Transactional
    public ExchangeResponse reject(Long id) {
        Exchange exchange = participantExchange(id);
        requireReceiver(exchange);
        requireStatus(exchange, ExchangeStatus.PENDING);
        exchange.setStatus(ExchangeStatus.REJECTED);
        return ExchangeResponse.from(update(exchange));
    }
    @Transactional
    public ExchangeResponse complete(Long id) {
        Exchange exchange = participantExchange(id);
        requireStatus(exchange, ExchangeStatus.ACCEPTED);
        exchange.setStatus(ExchangeStatus.COMPLETED);
        return ExchangeResponse.from(update(exchange));
    }
    @Transactional
    public ExchangeResponse cancel(Long id) {
        Exchange exchange = participantExchange(id);
        User user = authService.getAuthenticatedUser();
        if (!exchange.getRequester().getId().equals(user.getId()))
            throw new BusinessException("Solo el solicitante puede cancelar la solicitud");
        requireStatus(exchange, ExchangeStatus.PENDING);
        exchange.setStatus(ExchangeStatus.CANCELLED);
        return ExchangeResponse.from(update(exchange));
    }
    private Exchange participantExchange(Long id) {
        Exchange exchange = exchangeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Intercambio no encontrado"));
        User user = authService.getAuthenticatedUser();
        if (!exchange.getRequester().getId().equals(user.getId()) &&
                !exchange.getReceiver().getId().equals(user.getId()))
            throw new BusinessException("No tienes permiso para gestionar este intercambio");
        return exchange;
    }
    private void requireReceiver(Exchange exchange) {
        User user = authService.getAuthenticatedUser();
        if (!exchange.getReceiver().getId().equals(user.getId()))
            throw new BusinessException("Solo el receptor puede realizar esta acción");
    }
    private void requireStatus(Exchange exchange, ExchangeStatus status) {
        if (exchange.getStatus() != status)
            throw new BusinessException("El intercambio no está en el estado requerido");
    }
    private Exchange update(Exchange exchange) {
        exchange.setUpdatedAt(LocalDateTime.now());
        return exchangeRepository.save(exchange);
    }
}
