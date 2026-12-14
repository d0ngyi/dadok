import { ShieldCheck } from 'lucide-react'

// 배포하기 전에 운영자 연락처를 꼭 적어 주세요 (개인정보 문의를 받을 이메일)
const CONTACT_EMAIL = ''
const EFFECTIVE_DATE = '2026년 12월 14일'

// /privacy : 개인정보처리방침 (회원가입의 "보기"에서 연결)
// 개인 프로젝트에 맞춘 기본 틀이에요. 서비스가 커지거나 수익이 생기면 전문가 검토를 받아 주세요.
export default function PrivacyPage() {
  return (
    <article className="policy-page">
      <header>
        <span className="auth-icon"><ShieldCheck size={24} /></span>
        <h1>개인정보처리방침</h1>
        <p className="muted">시행일: {EFFECTIVE_DATE}</p>
      </header>

      <p>
        다독다독(이하 “서비스”)은 독서 기록을 남기고 나누는 데 꼭 필요한 정보만 받아요.
        아래에 무엇을, 왜, 얼마 동안 보관하는지 적어 두었어요.
      </p>

      <section>
        <h2>1. 받는 정보</h2>
        <ul>
          <li><b>이메일로 가입할 때</b>: 이메일 주소, 비밀번호(복원할 수 없게 암호화해서 저장), 닉네임</li>
          <li><b>카카오로 가입할 때</b>: 카카오 회원 번호, 카카오 닉네임</li>
          <li><b>서비스를 쓰면서 생기는 정보</b>: 독서노트, 리뷰, 모은 문장, 책장, 공감·댓글·팔로우, 접속 기록(로그인 유지를 위한 쿠키)</li>
        </ul>
      </section>

      <section>
        <h2>2. 쓰는 곳</h2>
        <ul>
          <li>회원 확인, 로그인 유지, 비밀번호 찾기와 이메일 인증 메일 보내기</li>
          <li>독서 기록 저장과 통계, 공개로 정한 기록을 다른 독자에게 보여 주기</li>
          <li>신고 처리 등 서비스를 안전하게 운영하기</li>
        </ul>
        <p>광고나 마케팅에는 쓰지 않아요.</p>
      </section>

      <section>
        <h2>3. 보관 기간</h2>
        <p>회원 탈퇴를 하면 계정과 모든 기록을 바로 지워요. 법령에 따라 보관해야 하는 정보가 생기면 그 기간 동안만 따로 보관해요.</p>
      </section>

      <section>
        <h2>4. 다른 곳에 주거나 맡기는 경우</h2>
        <p>받은 정보를 다른 회사에 팔거나 주지 않아요. 서비스를 운영하려고 아래 일을 맡기고 있어요.</p>
        <ul>
          <li>서버와 데이터베이스 운영: 배포에 쓰는 클라우드 호스팅 업체</li>
          <li>메일 보내기(인증·비밀번호 찾기): 메일 발송 서비스</li>
          <li>책 정보 검색: 카카오 (검색어만 보내고 회원 정보는 보내지 않아요)</li>
        </ul>
      </section>

      <section>
        <h2>5. 회원의 권리</h2>
        <ul>
          <li>내 정보 보기와 고치기: 설정 화면에서 닉네임과 비밀번호를 바꿀 수 있어요.</li>
          <li>기록 공개 범위: 독서노트마다 공개·비공개를 고를 수 있어요.</li>
          <li>탈퇴: 설정 화면에서 언제든 탈퇴할 수 있고, 모든 기록이 함께 지워져요.</li>
        </ul>
      </section>

      <section>
        <h2>6. 만 14세 미만</h2>
        <p>만 14세 미만은 가입할 수 없어요.</p>
      </section>

      <section>
        <h2>7. 문의</h2>
        <p>
          개인정보에 관한 문의:{' '}
          {CONTACT_EMAIL ? <a href={`mailto:${CONTACT_EMAIL}`}>{CONTACT_EMAIL}</a> : <span className="muted">운영자 연락처 준비 중</span>}
        </p>
      </section>
    </article>
  )
}
