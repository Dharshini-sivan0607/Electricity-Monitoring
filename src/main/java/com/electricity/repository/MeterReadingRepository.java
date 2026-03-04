package com.electricity.repository;

import com.electricity.entity.MeterReading;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MeterReadingRepository extends JpaRepository<MeterReading, Long> {
    List<MeterReading> findByUserId(Long userId);
    
    @Query("SELECT mr FROM MeterReading mr WHERE mr.user.id = :userId ORDER BY mr.readingDate DESC LIMIT 1")
    Optional<MeterReading> findLatestReadingByUser(@Param("userId") Long userId);
    
    List<MeterReading> findTop12ByUserIdOrderByReadingDateDesc(Long userId);
}
