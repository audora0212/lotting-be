# Lotting Backend

민간임대주택 회원별로 납부 일정, 입금 내역, 환불 내역을 관리하는 API입니다. [관리 화면](https://github.com/audora0212/lotting)에서 입금을 등록하면 어느 차수까지 완납했고 얼마가 남았는지 계산합니다.

## 한 번에 두 차수의 납부금을 보내면

회원이 매번 한 차수에 맞춰 입금하는 건 아닙니다. 가령 1차와 2차에 각각 5,000원씩 내야 하는 회원이 한 번에 7,000원을 입금하면 다음과 같이 처리합니다.

| 차수 | 납부 예정액 | 반영한 금액 | 미납액 |
| --- | ---: | ---: | ---: |
| 1차 | 5,000원 | 5,000원 | 0원 |
| 2차 | 5,000원 | 2,000원 | 3,000원 |

[일반 입금](https://github.com/audora0212/lotting-be/blob/test/src/main/java/com/audora/lotting_be/service/CustomerService.java#L297-L349)은 앞 차수부터 채웁니다. 1차는 이날 완납으로 처리하고, 남은 2,000원을 2차에 반영합니다. [통합 테스트](https://github.com/audora0212/lotting-be/blob/test/src/test/java/com/audora/lotting_be/CustomerServiceIntegrationTest.java#L98-L150)에서 이 예시를 볼 수 있습니다.

대출금이나 자납금은 처리 방식이 다릅니다. 입금할 때 [지정한 차수](https://github.com/audora0212/lotting-be/blob/test/src/main/java/com/audora/lotting_be/service/CustomerService.java#L117-L179)에 금액을 나누고, 각 차수에 얼마씩 들어갔는지 입금 건별로 남깁니다.

## 지난 입금을 고칠 때 전체 내역을 다시 읽는 이유

위 예시에서 1차에 반영한 금액이 달라지면 2차로 넘어갈 금액도 바뀝니다. 그다음 입금이 어느 차수를 완납하는지도 달라질 수 있습니다.

그래서 [`recalculateEverything`](https://github.com/audora0212/lotting-be/blob/test/src/main/java/com/audora/lotting_be/service/CustomerService.java#L79-L201)에서 해당 회원의 차수별 납입액과 완납일을 초기화합니다. 면제와 할인을 적용한 뒤 거래 시각순으로 입금을 다시 배분해 완납일과 미납액, 초과 입금액을 계산합니다. 이 방식은 한 회원의 거래가 쌓일수록 다시 계산할 양도 늘어납니다.

## 엑셀 업로드

[입금 파일](src/main/java/com/audora/lotting_be/service/DepositExcelService.java)과 [환불 파일](src/main/java/com/audora/lotting_be/service/RefundService.java)은 따로 처리합니다. 여러 건을 올린 담당자가 현재 진행률을 볼 수 있도록 서버에서 SSE로 처리 상황을 보냅니다.

## 테스트

Java 17, Spring Boot, Spring Data JPA, MySQL, Apache POI를 사용합니다. [회원 관리와 납부 처리 통합 테스트](src/test/java/com/audora/lotting_be/CustomerServiceIntegrationTest.java)는 Testcontainers로 MySQL을 띄우므로 Docker를 먼저 실행해 주세요.

```sh
./gradlew test --tests '*CustomerServiceIntegrationTest'
```
