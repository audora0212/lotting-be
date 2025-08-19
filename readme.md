# Lotting Backend

## 개요(문제정의/요구사항)

- 도심역 민간임대주택 준비위의 회원·입금·단계별 납입·환불을 전산화
- 대출/자납, 면제/할인 등 복잡한 금전 로직을 데이터로 일관 처리
- 대용량 엑셀 업/다운, 진행상황 피드백, 보안·권한 관리 필요

## 왜 이런 설계를 택했는지

- 단순 CRUD를 넘어선 “금전 분배 규칙”을 명확히 하기 위해 도메인 중심 설계(Service 중심 규칙, Entity 최소 책임) 채택
- 입금 분배·상태 재계산을 순차/원자적으로 처리하도록 `CustomerService.recalculateEverything`에 응집
- Excel·파일 I/O는 응용서비스로 격리하여 도메인 순수성 유지, 테스트 용이성 확보
- Spring Data JPA로 트랜잭션 경계를 단순화하고 조회/쓰기 모델 일치 유지
- JWT 기반 보안과 CORS 분리 설정으로 프론트/운영 환경 민첩 대응
- Testcontainers로 실제 DB 근접 환경 테스트, 회귀 결함 최소화

## 아키텍처(컴포넌트)

- **Interfaces**: `controller` (REST, 인증/고객/입금/환불 등)
- **Application**: `service` (입금 분배/재계산, 환불 처리, Excel orchestration)
- **Domain**: `model` (Customer/Phase/DepositHistory/Fee 등), `repository` 인터페이스
- **Infrastructure**: JPA/Hibernate, MySQL, Security/JWT, Apache POI

## 데이터 모델(ERD 스케치)

핵심 관계: `Customer 1 - N Phase`, `Customer 1 - N DepositHistory`, `Fee 1 - N FeePerPhase`. 상태 요약은 `Status`에 집계 저장.

## 주요 시나리오(시퀀스)

1) 고객 생성 → 타입/군/차순에 맞는 `Fee` 조회 → `Phase` 자동 생성(예정일/금액 세팅) → 저장 후 상태 초기화
2) 입금 생성(일반) → `recalculateEverything` → 차수 순서로 부족분 충당, 완납 시 `fullpaiddate` 세팅 → 상태 집계 업데이트
3) 입금 생성(대출/자납) → 지정 차수에 한도 내 분배 → `allocationDetail` 기록 → 상태 업데이트

## 성능/이슈/트레이드오프

- 재계산은 단순/일관 우선으로 순차 처리: 대량 데이터 시 배치 단위/페이지 처리 필요
- Excel I/O는 스레드·메모리 압박 가능 → 템플릿/스트리밍 사용, 캐시 적용
- 원장성 보장을 위해 “분배 내역은 불변 기록 + 상태 집계는 파생” 패턴 사용

## 회고

- 잘된 점: 도메인 규칙 응집, 운영 시 시나리오 가시성, Testcontainers로 회귀 방지
- 어려웠던 점: 복잡한 예외 케이스(대출/자납/면제/할인 동시), 엑셀 포맷 다양성 대응
- 다음: 비동기 이벤트 기반 정산, 대용량 배치/아카이빙, CQRS로 조회 성능 개선

## API 명세

- springdoc-openapi: 앱 실행 후 `http://localhost:8080/swagger-ui` 방문
- 예시(cURL)

```bash
curl -X POST "http://localhost:8080/api/auth/signin" -H "Content-Type: application/json" -d '{"username":"admin","password":"pass"}'
```

## 테스트 전략

- 통합: Testcontainers + `@SpringBootTest`로 고객 생성/입금 분배/연체료 계산 등 핵심 5~8개
- 단위: Mockito로 서비스 단 로직 검증

## 운영 기록

- 버그: 특정 케이스에서 `depositPhase1` 수기값이 분배로직을 덮어씀 → 무시 규칙 추가(`0/1/2` 외 값은 분배 제외) → 재발 방지로 입력 검증 강화

## 프로젝트 구조

`config`, `controller`, `model`, `payload`, `repository`, `security`, `service`, `util`

## 참고 자료

- [사용 설명서 (PDF)](./사용설명서.pdf)
- [전산화 작업 설명 및 요약 (PDF)](./전산화%20작업%20설명%20및%20요약.pdf)
