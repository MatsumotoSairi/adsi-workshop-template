# DB 設計

## 1. ER 図

```
┌─────────────────┐       ┌─────────────────────────┐
│   departments   │       │       employees          │
├─────────────────┤       ├─────────────────────────┤
│ id (PK)         │◀──┐   │ id (PK)                 │
│ name            │   └───│ department_id (FK)       │
└─────────────────┘       │ name                    │
                          │ email (UNIQUE)          │
                          │ password                │
                          │ job_title               │
                          │ role                    │
                          │ active                  │
                          │ failed_login_attempts   │
                          │ locked_until            │
                          │ version                 │
                          │ created_at              │
                          │ updated_at              │
                          └────────┬────────────────┘
                                   │
                    ┌──────────────┼──────────────────┐
                    │              │                   │
                    ▼              ▼                   ▼
┌───────────────────────┐  ┌───────────────────────────────┐
│     attendances       │  │     overtime_requests          │
├───────────────────────┤  ├───────────────────────────────┤
│ id (PK)               │  │ id (PK)                       │
│ employee_id (FK)      │  │ applicant_id (FK → employees) │
│ work_date             │  │ target_date                   │
│ clock_in              │  │ expected_minutes              │
│ clock_out             │  │ reason                        │
│ work_minutes          │  │ status                        │
│ overtime_minutes      │  │ approver_id (FK → employees)  │
│ modified_by_id (FK)   │  │ rejection_comment             │
│ modified_reason       │  │ decided_at                    │
│ version               │  │ version                       │
│ created_at            │  │ created_at                    │
│ updated_at            │  │ updated_at                    │
└───────────────────────┘  └───────────────────────────────┘

UNIQUE(employee_id, work_date)
```

## 2. テーブル定義

### departments

| カラム | 型 | 制約 | 説明 |
|--------|------|------|------|
| id | BIGSERIAL | PK | 部署ID |
| name | VARCHAR(100) | NOT NULL, UNIQUE | 部署名 |
| created_at | TIMESTAMP | NOT NULL, DEFAULT now() | 作成日時 |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT now() | 更新日時 |

### employees

| カラム | 型 | 制約 | 説明 |
|--------|------|------|------|
| id | BIGSERIAL | PK | 社員ID |
| department_id | BIGINT | NOT NULL, FK → departments(id) | 所属部署 |
| name | VARCHAR(100) | NOT NULL | 氏名 |
| email | VARCHAR(255) | NOT NULL, UNIQUE | メールアドレス |
| password | VARCHAR(255) | NOT NULL | BCrypt ハッシュ |
| job_title | VARCHAR(100) | | 役職 |
| role | VARCHAR(20) | NOT NULL, CHECK (role IN ('EMPLOYEE','MANAGER','ADMIN')) | 権限ロール |
| active | BOOLEAN | NOT NULL, DEFAULT true | 有効フラグ |
| failed_login_attempts | INTEGER | NOT NULL, DEFAULT 0 | ログイン失敗回数 |
| locked_until | TIMESTAMP | | ロック解除日時 |
| version | BIGINT | NOT NULL, DEFAULT 0 | 楽観ロック |
| created_at | TIMESTAMP | NOT NULL, DEFAULT now() | 作成日時 |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT now() | 更新日時 |

### attendances

| カラム | 型 | 制約 | 説明 |
|--------|------|------|------|
| id | BIGSERIAL | PK | 勤怠ID |
| employee_id | BIGINT | NOT NULL, FK → employees(id) | 社員 |
| work_date | DATE | NOT NULL | 勤務日 |
| clock_in | TIME | | 出勤時刻 |
| clock_out | TIME | | 退勤時刻 |
| work_minutes | INTEGER | | 勤務時間（分） |
| overtime_minutes | INTEGER | | 残業時間（分） |
| modified_by_id | BIGINT | FK → employees(id) | 修正者 |
| modified_reason | VARCHAR(100) | | 修正理由 |
| version | BIGINT | NOT NULL, DEFAULT 0 | 楽観ロック |
| created_at | TIMESTAMP | NOT NULL, DEFAULT now() | 作成日時 |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT now() | 更新日時 |

**UNIQUE制約:** (employee_id, work_date)

### overtime_requests

| カラム | 型 | 制約 | 説明 |
|--------|------|------|------|
| id | BIGSERIAL | PK | 申請ID |
| applicant_id | BIGINT | NOT NULL, FK → employees(id) | 申請者 |
| target_date | DATE | NOT NULL | 対象日付 |
| expected_minutes | INTEGER | NOT NULL | 予定残業時間（分） |
| reason | VARCHAR(200) | NOT NULL | 理由 |
| status | VARCHAR(20) | NOT NULL, CHECK (status IN ('PENDING','APPROVED','REJECTED','CANCELLED')) | ステータス |
| approver_id | BIGINT | FK → employees(id) | 承認者 |
| rejection_comment | VARCHAR(200) | | 却下コメント |
| decided_at | TIMESTAMP | | 承認/却下日時 |
| version | BIGINT | NOT NULL, DEFAULT 0 | 楽観ロック |
| created_at | TIMESTAMP | NOT NULL, DEFAULT now() | 作成日時 |
| updated_at | TIMESTAMP | NOT NULL, DEFAULT now() | 更新日時 |

## 3. インデックス

| テーブル | インデックス | 用途 |
|---------|-------------|------|
| employees | idx_employees_email | ログイン時の検索 |
| employees | idx_employees_department_role | 部門長の検索 |
| attendances | idx_attendances_employee_date | 社員×日付での勤怠取得 |
| attendances | idx_attendances_work_date | 日付範囲での全社員勤怠取得 |
| overtime_requests | idx_ot_requests_applicant | 自分の申請一覧 |
| overtime_requests | idx_ot_requests_status | ステータス別の検索 |

## 4. 初期データ

```sql
-- 部署
INSERT INTO departments (name) VALUES ('営業部'), ('開発部'), ('総務部');

-- 管理者（初期ユーザー）
INSERT INTO employees (department_id, name, email, password, role)
VALUES (3, '管理者', 'admin@example.com', '$2a$10$...', 'ADMIN');
```

## 5. Flyway マイグレーション計画

| バージョン | ファイル名 | 内容 |
|-----------|-----------|------|
| V1 | V1__create_departments.sql | departments テーブル作成 |
| V2 | V2__create_employees.sql | employees テーブル作成 |
| V3 | V3__create_attendances.sql | attendances テーブル作成 |
| V4 | V4__create_overtime_requests.sql | overtime_requests テーブル作成 |
| V5 | V5__insert_initial_data.sql | 初期部署・管理者データ |
