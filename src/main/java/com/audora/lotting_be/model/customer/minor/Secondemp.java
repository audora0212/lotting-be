package com.audora.lotting_be.model.customer.minor;

import jakarta.persistence.Embeddable;
import java.time.LocalDate;
import lombok.Data;

@Embeddable
@Data
public class Secondemp {
  private String secondemptimes; // 차순
  private LocalDate secondempdate; // 지급일자
}
