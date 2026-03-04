package com.electricity.repository;

import com.electricity.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BillRepository extends JpaRepository<Bill, Long> {
    List<Bill> findByUserId(Long userId);
    
    @Query("SELECT b FROM Bill b WHERE b.user.id = :userId ORDER BY b.billDate DESC LIMIT :limit")
    List<Bill> findTopByUserIdOrderByBillDateDesc(@Param("userId") Long userId, @Param("limit") int limit);
    
    List<Bill> findTop3ByUserIdOrderByBillDateDesc(Long userId);
    List<Bill> findTop6ByUserIdOrderByBillDateDesc(Long userId);
    List<Bill> findTop12ByUserIdOrderByBillDateDesc(Long userId);
    List<Bill> findTop1ByUserIdOrderByBillDateDesc(Long userId);
}
