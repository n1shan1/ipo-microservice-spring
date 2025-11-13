package com.ipo.app.repository;

import com.ipo.app.entity.IPOApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<IPOApplication, Long> {

    Optional<IPOApplication> findByIdempotencyKey(String idempotencyKey);

    boolean existsByIdempotencyKey(String idempotencyKey);

    Optional<IPOApplication> findByIpoIdAndInvestorId(String ipoId, String investorId);

    Optional<IPOApplication> findByApplicationId(String applicationId);

    List<IPOApplication> findByIpoIdAndStatus(String ipoId, IPOApplication.Status status);
}