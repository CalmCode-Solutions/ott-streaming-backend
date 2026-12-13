package com.example.ott.repository;

import com.example.ott.entity.Subscription;
import com.example.ott.entity.SubscriptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByUserIdOrderByStartDateDesc(Long userId);

    @Query("SELECT s FROM Subscription s WHERE s.user.id = :userId AND s.status = :status AND s.endDate > :now ORDER BY s.endDate DESC")
    List<Subscription> findActiveSubscriptions(@Param("userId") Long userId,
                                               @Param("status") SubscriptionStatus status,
                                               @Param("now") Instant now);

    default Optional<Subscription> findCurrentActive(Long userId, Instant now) {
        List<Subscription> activeList = findActiveSubscriptions(userId, SubscriptionStatus.ACTIVE, now);
        return activeList.isEmpty() ? Optional.empty() : Optional.of(activeList.get(0));
    }

    boolean existsByUserIdAndStatusAndEndDateAfter(Long userId, SubscriptionStatus status, Instant now);

    long countByStatusAndEndDateAfter(SubscriptionStatus status, Instant now);
}
