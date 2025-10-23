-- 기본 관리자 계정 추가 (username: admin, password: admin123)
INSERT INTO managers (id, username, password)
VALUES (1, 'admin', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG');

INSERT INTO manager_roles (manager_id, role)
VALUES (1, 'ROLE_ADMIN');

-- 샘플 요금제 데이터
INSERT INTO fee (groupname, floor, batch, type, supplyarea, priceperp, price, paymentratio, paysum)
VALUES ('A', '10', '1', 'Type1', 100, 2000000, 200000000, 0.1, 20000000);

INSERT INTO fee_per_phase (phase_number, phasefee, phasedate, fee_id)
VALUES (1, 5000000, '1달', 1),
       (2, 5000000, '2달', 1),
       (3, 10000000, '3달', 1);
