# ============================================================
# 다독다독 배포용 Dockerfile (프론트 + 백엔드를 jar 하나로)
#   1단계: React 화면 빌드 (npm run build → dist)
#   2단계: dist 를 Spring 의 static 폴더에 넣고 jar 만들기
#   3단계: jar 만 들고 가볍게 실행
# Railway·Render 같은 곳은 이 파일을 보고 알아서 빌드해 준다.
# ============================================================

# ---------- 1단계: 프론트엔드 ----------
FROM node:22-alpine AS web
WORKDIR /web
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci
COPY frontend/ ./
RUN npm run build

# ---------- 2단계: 백엔드 ----------
FROM eclipse-temurin:21-jdk AS api
WORKDIR /app
# gradle 파일을 먼저 복사해서 라이브러리 내려받기를 캐시해 둔다 (코드만 바뀌면 빨라짐)
COPY backend/gradlew backend/build.gradle backend/settings.gradle ./
COPY backend/gradle ./gradle
RUN chmod +x gradlew && ./gradlew dependencies --no-daemon -q > /dev/null
COPY backend/src ./src
COPY --from=web /web/dist/ ./src/main/resources/static/
RUN ./gradlew bootJar -x test --no-daemon -q

# ---------- 3단계: 실행 ----------
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=api /app/build/libs/dadok-0.0.1-SNAPSHOT.jar app.jar
ENV SPRING_PROFILES_ACTIVE=prod
ENV TZ=Asia/Seoul
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
