package com.audora.lotting_be.repository;

import com.audora.lotting_be.model.customer.Phase;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PhaseRepository extends JpaRepository<Phase, Long> {
  List<Phase> findByCustomerId(Integer customerId);
}
