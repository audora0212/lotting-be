package com.audora.lotting_be.model.customer.minor;

import jakarta.persistence.Embeddable;
import java.time.LocalDate;
import lombok.Data;

@Embeddable
@Data
public class Firstemp {
  private String firstemptimes; // 차순
  private LocalDate firstempdate; // 지급일자
}
