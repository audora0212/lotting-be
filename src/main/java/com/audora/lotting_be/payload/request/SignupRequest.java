// src/main/java/com/audora/lotting_be/payload/request/SignupRequest.java
package com.audora.lotting_be.payload.request;

import java.util.Set;
import lombok.Data;

@Data
public class SignupRequest {
  private String username;
  private String email;
  private String password;
  private Set<String> roles;
}
