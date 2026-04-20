package com.duelsim.repository;

import com.duelsim.domain.entity.QueueEntry;
import com.duelsim.domain.enums.QueueStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface QueueEntryRepository extends JpaRepository<QueueEntry, UUID> {

    @Query("SELECT q FROM QueueEntry q WHERE q.status = :status ORDER BY q.joinedAt ASC")
    List<QueueEntry> findByStatusOrderByJoinedAtAsc(QueueStatus status);

    boolean existsByPlayerIdAndStatus(UUID playerId, QueueStatus status);
}
