# Unit 0: 共通基盤 + 認証

## 目的

2人が完全独立で並行作業できる土台を作る。
「ログインして画面が見える」状態まで持っていき、Unit 1/2 は Service + Controller + 画面を足すだけにする。

## Phase / 担当

**Phase A** — ペア作業（1h）

## スコープ

### Backend

| # | カテゴリ | 内容 |
|---|---------|------|
| 1 | プロジェクト | Gradle / Spring Boot 3.x / Java 21 / 依存定義 |
| 2 | 設定 | application.yml, application-test.yml |
| 3 | Flyway | V1〜V5: 全テーブル作成 + 初期データ |
| 4 | Enum | Role, RequestStatus |
| 5 | Entity | Department, Employee, Attendance, OvertimeRequest |
| 6 | Repository | 全4つの interface 定義 |
| 7 | Value Object | WorkDuration |
| 8 | 認証 | AuthService + AuthController (login/logout/me) |
| 9 | Security | SecurityConfig（全エンドポイントの認可ルール確定） |
| 10 | エラー | GlobalExceptionHandler, ErrorResponse, BusinessException |
| 11 | テスト | Entity ロジック + Repository + 認証の統合テスト |

### Frontend

| # | 内容 |
|---|------|
| 1 | Next.js 14 / TypeScript / Tailwind CSS / App Router |
| 2 | `lib/api-client.ts` — fetch ラッパー + withBasePath + 401 ハンドリング |
| 3 | `lib/types.ts` — 全 DTO 型定義 |
| 4 | 共通レイアウト + `Navigation`（全リンク定義、ロール別表示切替） |
| 5 | ログイン画面 (`/login`) — LoginForm + エラー表示 |
| 6 | 認証ガード — 未ログインは `/login` にリダイレクト |
| 7 | 各ページの placeholder（「実装予定」表示のみ） |

### Security 認可ルール（ここで確定）

```java
.requestMatchers("/api/auth/login").permitAll()
.requestMatchers("/api/admin/**").hasRole("ADMIN")
.requestMatchers("/api/overtime-requests/pending").hasRole("MANAGER")
.requestMatchers("/api/overtime-requests/*/approve").hasRole("MANAGER")
.requestMatchers("/api/overtime-requests/*/reject").hasRole("MANAGER")
.anyRequest().authenticated()
```

## テスト

| 種別 | 対象 |
|------|------|
| Entity 単体 | Employee — isLocked, incrementFailedAttempts, resetFailedAttempts |
| Entity 単体 | Attendance — calculateWorkMinutes, calculateOvertimeMinutes |
| Value Object | WorkDuration — 全計算パターン |
| Repository (@DataJpaTest) | 各 Repository の基本クエリ |
| 統合 (@SpringBootTest) | ログイン成功/失敗/ロック、認可チェック |
| Frontend | LoginForm バリデーション |

## 完了条件

- [ ] `./gradlew test` — GREEN
- [ ] ブラウザでログイン → ホーム画面表示（placeholder）→ ログアウト
- [ ] ADMIN 以外が /api/admin/** にアクセスすると 403
- [ ] `npm run build` — 成功
- [ ] Unit 1/2 の開発者が自分のパッケージに Service + Controller を追加するだけで動く

## ディレクトリ構成（完成形）

```
backend/src/main/java/com/example/attendance/
├── AttendanceApplication.java
├── config/
│   └── SecurityConfig.java
├── common/
│   ├── dto/ErrorResponse.java
│   └── exception/
│       ├── BusinessException.java
│       └── GlobalExceptionHandler.java
├── domain/
│   ├── enums/
│   │   ├── Role.java
│   │   └── RequestStatus.java
│   ├── department/
│   │   ├── Department.java
│   │   └── DepartmentRepository.java
│   ├── employee/
│   │   ├── Employee.java
│   │   └── EmployeeRepository.java
│   ├── attendance/
│   │   ├── Attendance.java
│   │   ├── AttendanceRepository.java
│   │   └── WorkDuration.java
│   └── overtime/
│       ├── OvertimeRequest.java
│       └── OvertimeRequestRepository.java
└── auth/
    ├── AuthService.java
    ├── AuthServiceImpl.java
    ├── AuthController.java
    └── dto/
        └── LoginRequest.java

backend/src/main/resources/db/migration/
├── V1__create_departments.sql
├── V2__create_employees.sql
├── V3__create_attendances.sql
├── V4__create_overtime_requests.sql
└── V5__insert_initial_data.sql

frontend/src/
├── app/
│   ├── layout.tsx
│   ├── login/page.tsx
│   ├── page.tsx              ← placeholder (Unit 2 で実装)
│   ├── attendances/page.tsx  ← placeholder
│   ├── employees/page.tsx    ← placeholder
│   ├── overtime-requests/
│   │   ├── page.tsx          ← placeholder
│   │   └── approval/page.tsx ← placeholder
│   └── admin/
│       └── attendances/page.tsx ← placeholder
├── components/
│   └── Navigation.tsx
└── lib/
    ├── api-client.ts
    └── types.ts
```
