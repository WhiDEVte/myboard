# myboard (Spring Boot + MyBatis)

## 빠른 시작
1) `src/main/resources/application.properties` 에서 Oracle 접속 정보를 채우세요.
2) Oracle에 테이블/시퀀스 생성 후 실행하세요. (사용하시는 스키마 SQL 적용)
3) 실행:
```bash
mvn spring-boot:run
```
4) 브라우저에서 `http://localhost:8080/board`

## 주의
- 페이지/상세/등록은 Oracle 전용 쿼리(`ROWNUM`, `SYSTIMESTAMP`)를 사용합니다.
- 매퍼 XML은 `src/main/resources/mapper`에 있습니다.
