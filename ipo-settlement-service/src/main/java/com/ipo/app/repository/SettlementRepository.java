package com.ipo.app.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ipo.app.entity.Settlement;

@Repository
public interface SettlementRepository extends JpaRepository<Settlement, Long> {

    List<Settlement> findByIpoId(String ipoId);

    List<Settlement> findBySettlementStatus(String status);

    Optional<Settlement> findByApplicationId(String applicationId);

    List<Settlement> findByInvestorId(String investorId);
}