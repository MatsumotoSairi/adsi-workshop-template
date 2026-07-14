# API 設計

## 1. 概要

- ベース URL: `/api`
- 認証: セッションベース（Spring Security）
- レスポンス形式: JSON
- エラーレスポンス: 統一形式（後述）

## 2. エンドポイント一覧

### 認証 API

| メソッド | パス | 説明 | 権限 |
|---------|------|------|------|
| POST | /api/auth/login | ログイン | 未認証 |
| POST | /api/auth/logout | ログアウト | 認証済み |
| GET | /api/auth/me | ログインユーザー情報取得 | 認証済み |

### 打刻 API

| メソッド | パス | 説明 | 権限 |
|---------|------|------|------|
| POST | /api/attendances/clock-in | 出勤打刻 | 認証済み |
| POST | /api/attendances/clock-out | 退勤打刻 | 認証済み |
| GET | /api/attendances/today | 当日の勤怠取得 | 認証済み |
| GET | /api/attendances?year={}&month={} | 自分の月別勤怠一覧 | 認証済み |

### 勤怠管理 API（管理者）

| メソッド | パス | 説明 | 権限 |
|---------|------|------|------|
| GET | /api/admin/attendances?year={}&month={}&employeeId={}&departmentId={} | 全社員の勤怠一覧 | ADMIN |
| PUT | /api/admin/attendances/{id} | 勤怠時刻修正 | ADMIN |
| POST | /api/admin/attendances | 勤怠追加登録（未打刻日） | ADMIN |

### 残業申請 API

| メソッド | パス | 説明 | 権限 |
|---------|------|------|------|
| POST | /api/overtime-requests | 残業申請作成 | 認証済み |
| GET | /api/overtime-requests | 自分の申請一覧 | 認証済み |
| PATCH | /api/overtime-requests/{id}/cancel | 申請キャンセル | 認証済み(本人) |
| GET | /api/overtime-requests/pending | 自部門の承認待ち一覧 | MANAGER |
| PATCH | /api/overtime-requests/{id}/approve | 承認 | MANAGER |
| PATCH | /api/overtime-requests/{id}/reject | 却下 | MANAGER |

### 社員管理 API（管理者）

| メソッド | パス | 説明 | 権限 |
|---------|------|------|------|
| GET | /api/admin/employees | 社員一覧 | ADMIN |
| POST | /api/admin/employees | 社員登録 | ADMIN |
| PUT | /api/admin/employees/{id} | 社員編集 | ADMIN |
| PATCH | /api/admin/employees/{id}/deactivate | 社員無効化 | ADMIN |
| PATCH | /api/admin/employees/{id}/activate | 社員有効化 | ADMIN |
| PATCH | /api/admin/employees/{id}/reset-password | パスワードリセット | ADMIN |

### 部署 API

| メソッド | パス | 説明 | 権限 |
|---------|------|------|------|
| GET | /api/departments | 部署一覧 | 認証済み |

## 3. リクエスト/レスポンス詳細

### POST /api/auth/login

**Request:**
```json
{
  "email": "tanaka@example.com",
  "password": "password123"
}
```

**Response (200):**
```json
{
  "id": 1,
  "name": "田中太郎",
  "email": "tanaka@example.com",
  "department": { "id": 1, "name": "営業部" },
  "jobTitle": "主任",
  "role": "EMPLOYEE"
}
```

**Response (401):**
```json
{
  "error": "AUTHENTICATION_FAILED",
  "message": "メールアドレスまたはパスワードが正しくありません"
}
```

**Response (423):**
```json
{
  "error": "ACCOUNT_LOCKED",
  "message": "アカウントがロックされています。30分後に再試行してください"
}
```

### POST /api/attendances/clock-in

**Request:** (ボディなし)

**Response (200):**
```json
{
  "id": 1,
  "workDate": "2026-07-14",
  "clockIn": "09:00",
  "clockOut": null,
  "workMinutes": null,
  "overtimeMinutes": null
}
```

**Response (409):**
```json
{
  "error": "ALREADY_CLOCKED_IN",
  "message": "本日は既に出勤打刻済みです"
}
```

### POST /api/attendances/clock-out

**Request:** (ボディなし)

**Response (200):**
```json
{
  "id": 1,
  "workDate": "2026-07-14",
  "clockIn": "09:00",
  "clockOut": "18:30",
  "workMinutes": 510,
  "overtimeMinutes": 30
}
```

**Response (409):**
```json
{
  "error": "NOT_CLOCKED_IN",
  "message": "出勤打刻がされていません"
}
```

### GET /api/attendances?year=2026&month=7

**Response (200):**
```json
{
  "year": 2026,
  "month": 7,
  "records": [
    {
      "id": 1,
      "workDate": "2026-07-01",
      "clockIn": "08:55",
      "clockOut": "18:10",
      "workMinutes": 495,
      "overtimeMinutes": 15
    },
    {
      "id": null,
      "workDate": "2026-07-02",
      "clockIn": null,
      "clockOut": null,
      "workMinutes": null,
      "overtimeMinutes": null
    }
  ]
}
```

### POST /api/overtime-requests

**Request:**
```json
{
  "targetDate": "2026-07-15",
  "expectedMinutes": 60,
  "reason": "クライアント向け資料の締切対応"
}
```

**Response (201):**
```json
{
  "id": 1,
  "targetDate": "2026-07-15",
  "expectedMinutes": 60,
  "reason": "クライアント向け資料の締切対応",
  "status": "PENDING",
  "createdAt": "2026-07-14T10:00:00"
}
```

**Response (400):**
```json
{
  "error": "NO_MANAGER_IN_DEPARTMENT",
  "message": "所属部署に部門長が設定されていないため申請できません"
}
```

### PATCH /api/overtime-requests/{id}/reject

**Request:**
```json
{
  "comment": "当日は他メンバーで対応可能です"
}
```

**Response (200):**
```json
{
  "id": 1,
  "status": "REJECTED",
  "rejectionComment": "当日は他メンバーで対応可能です",
  "decidedAt": "2026-07-14T14:00:00"
}
```

### PUT /api/admin/attendances/{id}

**Request:**
```json
{
  "clockIn": "09:00",
  "clockOut": "18:00",
  "reason": "打刻忘れのため本人申告に基づき修正"
}
```

**Response (200):**
```json
{
  "id": 5,
  "workDate": "2026-07-10",
  "clockIn": "09:00",
  "clockOut": "18:00",
  "workMinutes": 480,
  "overtimeMinutes": 0,
  "modifiedBy": { "id": 10, "name": "管理者" },
  "modifiedReason": "打刻忘れのため本人申告に基づき修正"
}
```

### POST /api/admin/employees

**Request:**
```json
{
  "name": "田中太郎",
  "email": "tanaka@example.com",
  "departmentId": 1,
  "jobTitle": "主任",
  "role": "EMPLOYEE",
  "password": "initialPass123"
}
```

**Response (201):**
```json
{
  "id": 1,
  "name": "田中太郎",
  "email": "tanaka@example.com",
  "department": { "id": 1, "name": "営業部" },
  "jobTitle": "主任",
  "role": "EMPLOYEE",
  "active": true
}
```

## 4. エラーレスポンス形式

すべてのエラーは以下の統一形式で返す:

```json
{
  "error": "ERROR_CODE",
  "message": "ユーザー向けメッセージ",
  "details": [
    { "field": "email", "message": "メールアドレスの形式が正しくありません" }
  ]
}
```

| HTTP Status | 用途 |
|-------------|------|
| 400 | バリデーションエラー、業務ルール違反 |
| 401 | 未認証 |
| 403 | 権限不足 |
| 404 | リソース未存在 |
| 409 | 状態の競合（二重打刻等） |
| 423 | アカウントロック中 |

## 5. 認証・認可

- 未認証のリクエストには 401 を返す
- `/api/auth/login` のみ未認証でアクセス可能
- `/api/admin/**` は ADMIN ロールのみ
- `/api/overtime-requests/pending`, `/approve`, `/reject` は MANAGER ロールのみ
- セッション Cookie: `JSESSIONID`（HttpOnly, Secure, SameSite=Strict）
