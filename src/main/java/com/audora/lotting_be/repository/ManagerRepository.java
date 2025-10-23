// src/main/java/com/audora/lotting_be/repository/ManagerRepository.java
package com.audora.lotting_be.repository;

import com.audora.lotting_be.model.manager.Manager;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ManagerRepository extends JpaRepository<Manager, Long> {
  Optional<Manager> findByUsername(String username);

  Boolean existsByUsername(String username);
}
