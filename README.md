# 백엔드

## 실행 방법

1. **프로젝트 빌드 및 실행**
  - Docker 환경 실행
     ```bash
     docker build -t base-backend .
     docker run --name base-backend-container -d -p 8080:8080 base-backend
     ```

2. **Swagger API 명세 확인**
   - 서버 실행 후 [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html) 에서 API 명세 및 테스트 가능

3. **H2 DB 콘솔 접속**
   - [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
   - JDBC URL: `jdbc:h2:mem:testdb`
   - 사용자명/비밀번호: `sa` / (비밀번호 없음)



### 구조 및 설계
- **Layered Architecture**: Controller → Service / Impl(Domain) → Repository
- **AOP 적용**: RateLimit, Logging 등 횡단 관심사를 Aspect로 분리
- **Exception Handling**: CustomException + ErrorCode로 일관된 예외 처리
- **테스트 코드**: 주요 UseCase 단위 테스트 작성