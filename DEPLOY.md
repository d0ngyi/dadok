# 다독다독 배포 안내서

화면(React)과 서버(Spring)를 **jar 하나로 묶어서 한 주소**에서 돌려요.
루트의 `Dockerfile`이 그 일을 다 해 줘서, 배포 사이트에는 GitHub 저장소만 연결하면 돼요.

```
https://내주소/            → React 화면 (새로고침해도 404 없음)
https://내주소/api/...      → Spring API
https://내주소/oauth2/...   → 카카오 로그인
```

---

## 0. 미리 확인

- [ ] `application-local.properties`가 GitHub에 올라가지 않았는지 확인해요 (`.gitignore`에 있어요). 이 파일은 도커 이미지에도 안 들어가요 (`.dockerignore`).
- [ ] 비밀번호·키는 **배포 사이트의 환경 변수(Variables)** 에만 넣어요. 코드나 채팅에 붙여 넣지 마세요.
- [ ] `frontend/src/pages/PrivacyPage.jsx`의 `CONTACT_EMAIL`을 채웠는지 확인해요.

## 1. Railway에 올리기 (추천)

Railway는 Dockerfile과 PostgreSQL을 클릭 몇 번으로 붙일 수 있어요.
요금은 바뀔 수 있으니 [Railway 요금 안내](https://docs.railway.com/pricing/plans)를 꼭 확인하세요.
(2026년 12월 기준: 카드 없이 30일·$5 체험이 있고, 이후 Free 플랜은 월 $5 사용량까지 무료, Hobby 플랜은 월 $5예요.)

1. railway.com 가입 → **New Project → Deploy from GitHub repo** → 다독다독 저장소 선택
   - 저장소 맨 위에 있는 `Dockerfile`을 알아서 찾아 빌드해요. 첫 빌드는 5분쯤 걸려요.
2. 같은 프로젝트에서 **+ New → Database → PostgreSQL** 추가
3. 앱 서비스 → **Settings → Networking → Generate Domain** 으로 주소 만들기
   (예: `https://dadok-production.up.railway.app`)
4. 앱 서비스 → **Variables** 에 아래 표대로 넣기 → 저장하면 다시 배포돼요

| 이름 | 값 | 설명 |
|---|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}` | DB 주소 (Railway가 값을 채워 줘요) |
| `SPRING_DATASOURCE_USERNAME` | `${{Postgres.PGUSER}}` | DB 사용자 |
| `SPRING_DATASOURCE_PASSWORD` | `${{Postgres.PGPASSWORD}}` | DB 비밀번호 |
| `KAKAO_API_KEY` | 카카오 REST API 키 | 책 검색 + 카카오 로그인 (필수) |
| `KAKAO_CLIENT_SECRET` | 카카오 Client Secret | 카카오 콘솔에서 켰다면 |
| `APP_PUBLIC_URL` | `https://내주소` (끝에 `/` 없이) | 메일 속 링크 주소 |
| `BREVO_API_KEY` | Brevo API 키 | 메일 보내기 (선택, 3번 참고) |
| `APP_MAIL_FROM` | Brevo 에서 인증한 보내는 주소 (다독 Gmail) | 〃 |
| `DADOK_DEMO_ENABLED` | `true` | (선택) 체험 계정·예시 데이터 넣기 |
| `DADOK_DEMO_RETIRE` | `false` | (선택) 아래 '예시 데이터 줄 서기'를 끄고 싶을 때만 |

> `Postgres`는 DB 서비스 이름이에요. 이름을 바꿨다면 그 이름으로 적어요.
> `PORT`는 Railway가 알아서 넣어 줘요. 서버가 그 포트를 써요.

5. **Deployments → View Logs** 에서 `Started DadokApplication` 이 보이면 성공이에요.

### Render를 쓰고 싶다면
New → Web Service → 저장소 연결 → Runtime **Docker** 를 고르고, 위 표와 같은 환경 변수를 넣으면 돼요.
DB는 Render PostgreSQL을 만들고 접속 정보를 `jdbc:postgresql://호스트:5432/DB이름` 모양으로 바꿔서 넣어요.
무료 서비스는 쉬다가 첫 요청에 깨어나느라 느릴 수 있어요.

## 2. 카카오 개발자 콘솔 설정

배포 주소가 생기면 [developers.kakao.com](https://developers.kakao.com) → 내 애플리케이션에서 아래 두 가지를 추가해요.
(로컬 개발용 `http://localhost:8080/...` 은 지우지 말고 그대로 둬요.)

- **플랫폼 → Web → 사이트 도메인**: `https://내주소`
- **카카오 로그인 → Redirect URI**: `https://내주소/login/oauth2/code/kakao`

메뉴 이름은 콘솔 개편에 따라 조금 다를 수 있어요. 카카오 로그인이 `redirect_uri mismatch` 로 실패하면 이 주소가 한 글자라도 다른 거예요.

## 3. 진짜 메일 보내기 (Brevo)

메일 설정이 없으면 메일 대신 **서버 로그**에 링크가 찍혀요 (`[메일 - 개발 모드]`).

**Railway 는 Free·체험·Hobby 플랜에서 SMTP(Gmail 587 포트)를 막아 둬요** ([안내](https://docs.railway.com/networking/outbound-networking)).
그래서 배포에서는 https 로 보내는 **Brevo 웹 API** 를 써요. 하루 300통까지 무료예요.

1. [brevo.com](https://www.brevo.com) 가입 (다독 Gmail 로 가입하면 편해요)
2. **Senders, domains & dedicated IPs → Senders → Add a sender** 에서 다독 Gmail 을 보내는 주소로 추가 → Gmail 로 온 확인 메일의 링크 누르기
3. **SMTP & API → API Keys → Generate a new API key** 로 키 만들기 (`xkeysib-` 로 시작)
4. Railway Variables 에 `BREVO_API_KEY` = 그 키, `APP_MAIL_FROM` = 2번에서 인증한 주소
5. 다시 배포 → 로그에 `[메일] Brevo 로 보냈어요` 가 찍히면 성공

> 내 컴퓨터에서는 지금처럼 Gmail 앱 비밀번호(`spring.mail.*`)로 보내도 돼요. `BREVO_API_KEY` 가 있으면 Brevo 가 먼저 쓰여요.
> 처음 며칠은 스팸함으로 갈 수 있어요. 나중에 내 도메인을 사면 Brevo 에 도메인을 인증해서 더 잘 도착하게 할 수 있어요.

## 예시 데이터 줄 서기

예시 데이터는 진짜 사용자 글로 저절로 바뀌어 나가요.
- 진짜 사용자가 **공개 기록**을 하나 올리면 → 가장 오래된 예시 공개 기록 하나가 숨겨져요.
- 진짜 사용자가 **리뷰**를 하나 쓰면 → 가장 오래된 예시 리뷰 하나가 숨겨져요.
- 지우는 게 아니라 숨기는 거라, 진짜 사용자가 단 댓글·공감도 DB 에 남아요.
- 데이터를 넣은 뒤에는 `DADOK_DEMO_ENABLED` 를 꺼 두세요.
- 예시 데이터는 책 48권을 써요. 체험 계정이 10권, 예시 독자들이 나머지 38권에 한 권씩 기록해서 둘러보기에서 책이 겹치지 않아요.
- 예시 데이터 모양이 바뀌면(코드의 `SEED_VERSION`) `DADOK_DEMO_ENABLED=true` 로 한 번 배포할 때 **예전 예시 데이터를 지우고 새로 넣어요.** 진짜 사용자 데이터는 그대로예요.

## 4. 배포 뒤 점검

- [ ] `https://내주소` 첫 화면이 뜬다
- [ ] `https://내주소/notes` 에서 새로고침해도 화면이 뜬다
- [ ] 이메일로 가입 → (메일 또는 로그) 인증 링크가 `https://내주소/verify-email?...` 로 온다
- [ ] 카카오 로그인 → 첫 화면으로 돌아온다
- [ ] 책 검색이 된다 (안 되면 `KAKAO_API_KEY` 확인)

## 5. 내 컴퓨터에서 배포 모양 그대로 돌려 보기 (선택)

Docker Desktop이 있다면 프로젝트 맨 위 폴더에서:

```bash
docker build -t dadok .
docker run --rm -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/dadok \
  -e SPRING_DATASOURCE_USERNAME=내DB사용자 -e SPRING_DATASOURCE_PASSWORD=내DB비밀번호 \
  -e KAKAO_API_KEY=내키 -e APP_PUBLIC_URL=http://localhost:8080 \
  dadok
```

`http://localhost:8080` 으로 들어가면 돼요. (로그인 쿠키에 `Secure`가 붙지만 localhost 는 브라우저가 예외로 허용해요.)

## 무엇이 바뀌었나 (참고)

| 파일 | 하는 일 |
|---|---|
| `Dockerfile` | 프론트 빌드 → 백엔드 jar 에 넣기 → 실행 (3단계) |
| `.dockerignore` | `node_modules`, 빌드 결과, **비밀 파일**은 이미지에서 빼기 |
| `backend/.../application-prod.properties` | 배포 전용 설정 (포트, https 쿠키, 프록시 주소, 메일) |
| `backend/.../config/SpaConfig.java` | `/notes` 같은 화면 주소는 `index.html` 로 |
| `backend/.../config/SecurityConfig.java` | 로그인 화면은 React 가, 카카오 실패 시 `/login?error` |
| `frontend/src/api.js` | 카카오 로그인 주소: 개발은 `localhost:8080`, 배포는 같은 주소 |
