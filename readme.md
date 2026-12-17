# Lotting · 백엔드

민간임대주택 회원의 납부 일정과 입금, 환불 내역을 관리하는 Spring Boot API입니다. [관리 화면](https://github.com/audora0212/lotting)에서 입금 내역을 등록하면 차수별로 낸 금액과 앞으로 낼 금액을 계산합니다.

## 한 번에 두 차수의 납부금을 보내면

[통합 테스트](https://github.com/audora0212/lotting-be/blob/test/src/test/java/com/audora/lotting_be/CustomerServiceIntegrationTest.java#L98-L150)에는 차수마다 5,000원씩 내야 하는 회원이 7,000원을 한 번에 입금하는 경우가 있습니다.

| 차수 | 납부 예정액 | 이번 입금에서 배분한 금액 | 남은 금액 |
| --- | ---: | ---: | ---: |
| 1차 | 5,000원 | 5,000원 | 0원 |
| 2차 | 5,000원 | 2,000원 | 3,000원 |

[일반 입금](https://github.com/audora0212/lotting-be/blob/test/src/main/java/com/audora/lotting_be/service/CustomerService.java#L297-L349)은 앞 차수의 부족분부터 채웁니다. [대출·자납 금액은 지정된 차수에 배분합니다](https://github.com/audora0212/lotting-be/blob/test/src/main/java/com/audora/lotting_be/service/CustomerService.java#L117-L179).

## 과거 입금이 바뀌면

앞선 거래가 바뀌면 이후 입금에서 어느 차수를 얼마나 채워야 하는지도 달라집니다. 그래서 회원별로 [납부 상태를 다시 계산](https://github.com/audora0212/lotting-be/blob/test/src/main/java/com/audora/lotting_be/service/CustomerService.java#L79-L201)합니다.

1. 차수별 납입액과 완납일을 초기화하고 면제·할인을 반영해 납부 예정액을 구합니다.
2. 입금 내역을 거래 시각순으로 정렬한 뒤 각 차수에 다시 배분합니다.
3. 완납일과 미납액, 초과 입금액을 갱신합니다.

회원의 거래 이력이 길수록 다시 읽고 계산할 내역도 늘어납니다.

## 엑셀 처리

여러 건을 한꺼번에 등록할 때는 [입금](src/main/java/com/audora/lotting_be/service/DepositExcelService.java)과 [환불](src/main/java/com/audora/lotting_be/service/RefundService.java) 파일을 나눠 처리하고, 진행 상황을 SSE로 관리 화면에 전달합니다.

## 개발 환경

Java 17 · Spring Boot · Spring Data JPA · MySQL · Apache POI

[회원·납부 통합 테스트](src/test/java/com/audora/lotting_be/CustomerServiceIntegrationTest.java)는 Testcontainers로 MySQL을 띄웁니다. Docker가 실행 중인 환경에서 아래 명령으로 확인할 수 있습니다.

```sh
./gradlew test --tests '*CustomerServiceIntegrationTest'
```
