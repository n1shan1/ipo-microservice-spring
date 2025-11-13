package com.ipo.app.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.ipo.app.entity.Allotment;

@Repository
public interface AllotmentRepository extends JpaRepository<Allotment, Long> {
	Optional<Allotment> findTopByIpoIdOrderByIdDesc(String ipoId);
}