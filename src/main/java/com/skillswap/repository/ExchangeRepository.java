package com.skillswap.repository;

import com.skillswap.entity.Exchange;
import com.skillswap.entity.ExchangeStatus;
import com.skillswap.entity.User;
import com.skillswap.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ExchangeRepository extends JpaRepository<Exchange, Long> {
    List<Exchange> findByRequesterOrReceiver(User requester, User receiver);
    List<Exchange> findByReceiver(User receiver);
    List<Exchange> findByRequester(User requester);

    boolean existsByRequesterAndReceiverAndOfferedSkillAndRequestedSkillAndStatus(
            User requester, User receiver, Skill offeredSkill, Skill requestedSkill, ExchangeStatus status);

    @Query("select e from Exchange e where e.requester = ?1 or e.receiver = ?1")
    List<Exchange> findParticipating(User user);
    void deleteByRequesterOrReceiver(User requester, User receiver);
}
