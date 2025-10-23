// src/main/java/com/audora/lotting_be/model/manager/Manager.java
package com.audora.lotting_be.model.manager;

import jakarta.persistence.*;
import java.util.Set;
import lombok.Data;

@Entity
@Data
@Table(name = "managers")
public class Manager {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String username;

  @Column(nullable = false)
  private String password;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "manager_roles", joinColumns = @JoinColumn(name = "manager_id"))
  @Column(name = "role")
  private Set<String> roles;
}
