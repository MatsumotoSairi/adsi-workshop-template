# Unit 1: 社員管理 + 残業申請・承認

## 目的

管理者が社員を管理し、社員が残業申請→部門長が承認する一連の業務フローを実装する。

## Phase / 担当

**Phase B** — 開発者 A（2h、Unit 2 と並列）

## 依存

- Unit 0（全 Entity, Repository, 認証, Security, エラーハンドリング）

## ユーザーストーリー

- EMP-1, EMP-2, EMP-3（社員管理）
- OT-1, OT-2, OT-3（残業申請・承認）

## API

### 社員管理

| メソッド | パス | 説明 |
|---------|------|------|
| GET | /api/departments | 部署一覧 |
| GET | /api/admin/employees | 社員一覧 |
| POST | /api/admin/employees | 社員登録 |
| PUT | /api/admin/employees/{id} | 社員編集 |
| PATCH | /api/admin/employees/{id}/deactivate | 無効化 |
| PATCH | /api/admin/employees/{id}/activate | 有効化 |
| PATCH | /api/admin/employees/{id}/reset-password | パスワードリセット |

### 残業申請・承認

| メソッド | パス | 説明 |
|---------|------|------|
| POST | /api/overtime-requests | 残業申請作成 |
| GET | /api/overtime-requests | 自分の申請一覧 |
| PATCH | /api/overtime-requests/{id}/cancel | キャンセル |
| GET | /api/overtime-requests/pending | 承認待ち一覧(部門長) |
| PATCH | /api/overtime-requests/{id}/approve | 承認(部門長) |
| PATCH | /api/overtime-requests/{id}/reject | 却下(部門長) |

## Backend 実装

### パッケージ: `domain/employee/`（追加ファイル）

- `EmployeeService` (interface)
- `EmployeeServiceImpl`
- `EmployeeController` (/api/admin/employees)
- `DepartmentController` (/api/departments)
- `dto/` — EmployeeCreateRequest, EmployeeUpdateRequest, PasswordResetRequest, EmployeeResponse, DepartmentResponse

### パッケージ: `domain/overtime/`（追加ファイル）

- `OvertimeRequestService` (interface)
- `OvertimeRequestServiceImpl`
- `OvertimeRequestController` (/api/overtime-requests)
- `dto/` — OvertimeRequestCreateRequest, OvertimeRejectRequest, OvertimeRequestResponse

### 業務ルール

| ルール | 実装箇所 |
|--------|---------|
| メール一意チェック | EmployeeService.create |
| パスワード BCrypt | EmployeeService.create / resetPassword |
| 部門長不在で申請不可 (BR-10) | OvertimeRequestService.create |
| 対象日 ≥ 今日 (BR-8) | OvertimeRequestService.create |
| 30分単位チェック | OvertimeRequestService.create |
| キャンセルは PENDING のみ | OvertimeRequestService.cancel |
| 承認は自部門のみ (BR-9) | OvertimeRequestService.approve/reject |

## Frontend 実装

### S-7: 社員管理画面 (`/employees`)

- `EmployeeTable` — 一覧（ロール/状態バッジ付き）
- `EmployeeForm` — 登録/編集モーダル
- 無効化/有効化/パスワードリセット操作

### S-4: 残業申請画面 (`/overtime-requests`)

- `OvertimeRequestForm` — 日付(カレンダー) / 時間(セレクト) / 理由(テキストエリア)
- `RequestList` — 申請履歴（ステータスバッジ + キャンセルボタン）
- 却下コメント表示

### S-5: 残業承認画面 (`/overtime-requests/approval`)

- `ApprovalList` — 承認待ち一覧
- 承認/却下ボタン + 却下コメント入力ダイアログ

## テスト

| 種別 | 対象 |
|------|------|
| Service 単体 | EmployeeService — 登録/メール重複/編集/無効化/パスワードリセット |
| Service 単体 | OvertimeRequestService — 申請/部門長不在/過去日付/承認/却下/キャンセル |
| Controller (@WebMvcTest) | EmployeeController — CRUD + ADMIN 権限チェック |
| Controller (@WebMvcTest) | OvertimeRequestController — 全操作 + MANAGER 権限チェック |
| 統合 (@SpringBootTest) | 社員登録 → 残業申請 → 承認 の一連フロー |
| Frontend (Vitest) | EmployeeForm バリデーション、OvertimeRequestForm バリデーション |

## 完了条件

- [ ] 管理者でログインし社員を登録/編集/無効化できる
- [ ] 一般社員が残業申請を提出できる
- [ ] 部門長が自部門の申請を承認/却下できる
- [ ] 部門長不在の部署では申請がエラーになる
- [ ] 全テスト GREEN

## 結合時の注意

- `SecurityConfig` は触らない（Unit 0 で確定済み）
- Navigation も触らない（Unit 0 で全リンク定義済み）
- 追加するファイルは `domain/employee/`, `domain/overtime/`, `frontend/app/employees/`, `frontend/app/overtime-requests/` 配下のみ
