package com.ipo.app.repository;

import com.ipo.app.entity.Mandate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MandateRepository extends JpaRepository<Mandate, Long> {

    Optional<Mandate> findByApplicationId(String applicationId);
}