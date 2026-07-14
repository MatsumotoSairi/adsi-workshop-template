# ドメインモデル設計

## 1. ドメイン概要図

```
┌─────────────────────────────────────────────────────────┐
│                    勤怠管理ドメイン                        │
│                                                         │
│  ┌──────────┐    ┌──────────────┐    ┌───────────────┐  │
│  │ Employee │───▶│ Attendance   │    │ OvertimeRequest│  │
│  │ (社員)   │    │ (勤怠記録)    │    │ (残業申請)     │  │
│  └────┬─────┘    └──────────────┘    └───────────────┘  │
│       │                                                  │
│       ▼                                                  │
│  ┌──────────┐                                           │
│  │Department│                                           │
│  │ (部署)   │                                           │
│  └──────────┘                                           │
└─────────────────────────────────────────────────────────┘
```

## 2. Entity

### Employee（社員）

| フィールド | 型 | 制約 | 説明 |
|-----------|------|------|------|
| id | Long | PK, 自動採番 | 社員ID |
| name | String | NOT NULL, max 100 | 氏名 |
| email | String | NOT NULL, UNIQUE, max 255 | メールアドレス（ログインID） |
| password | String | NOT NULL | BCrypt ハッシュ |
| department | Department | NOT NULL, FK | 所属部署 |
| jobTitle | String | max 100 | 役職 |
| role | Role (enum) | NOT NULL | EMPLOYEE / MANAGER / ADMIN |
| active | boolean | NOT NULL, default true | 有効/無効 |
| failedLoginAttempts | int | NOT NULL, default 0 | 連続ログイン失敗回数 |
| lockedUntil | LocalDateTime | nullable | ロック解除日時 |
| version | Long | @Version | 楽観ロック |

**ビジネスルール:**
- `isLocked()`: lockedUntil が現在時刻より後なら true
- `incrementFailedAttempts()`: 5回到達で lockedUntil を30分後に設定
- `resetFailedAttempts()`: ログイン成功時にリセット

### Department（部署）

| フィールド | 型 | 制約 | 説明 |
|-----------|------|------|------|
| id | Long | PK, 自動採番 | 部署ID |
| name | String | NOT NULL, UNIQUE, max 100 | 部署名 |

**ビジネスルール:**
- 部門長の取得は Employee 側で `role = MANAGER AND department = this` で検索

### Attendance（勤怠記録）

| フィールド | 型 | 制約 | 説明 |
|-----------|------|------|------|
| id | Long | PK, 自動採番 | 勤怠ID |
| employee | Employee | NOT NULL, FK | 社員 |
| workDate | LocalDate | NOT NULL | 勤務日 |
| clockIn | LocalTime | nullable | 出勤時刻（分単位） |
| clockOut | LocalTime | nullable | 退勤時刻（分単位） |
| workMinutes | Integer | nullable | 勤務時間（分） |
| overtimeMinutes | Integer | nullable | 残業時間（分） |
| modifiedBy | Employee | nullable, FK | 修正者（管理者が修正した場合） |
| modifiedReason | String | max 100 | 修正理由 |
| version | Long | @Version | 楽観ロック |

**複合ユニーク制約:** (employee_id, work_date)

**ビジネスルール:**
- `calculateWorkMinutes()`: clockOut - clockIn - 休憩控除（6h超で60分控除）
- `calculateOvertimeMinutes()`: max(0, workMinutes - 480)
- 退勤打刻時または管理者修正時に自動計算

### OvertimeRequest（残業申請）

| フィールド | 型 | 制約 | 説明 |
|-----------|------|------|------|
| id | Long | PK, 自動採番 | 申請ID |
| applicant | Employee | NOT NULL, FK | 申請者 |
| targetDate | LocalDate | NOT NULL | 対象日付 |
| expectedMinutes | Integer | NOT NULL | 予定残業時間（分、30分単位） |
| reason | String | NOT NULL, max 200 | 理由 |
| status | RequestStatus (enum) | NOT NULL | PENDING / APPROVED / REJECTED / CANCELLED |
| approver | Employee | nullable, FK | 承認者（部門長） |
| rejectionComment | String | max 200 | 却下コメント |
| decidedAt | LocalDateTime | nullable | 承認/却下日時 |
| version | Long | @Version | 楽観ロック |

**ビジネスルール:**
- 申請時に申請者の部署に部門長が存在することを確認
- targetDate は申請日以降のみ
- キャンセルは PENDING 状態のみ可能
- 承認/却下は approver の部署 = applicant の部署 であること

## 3. Value Object

### WorkDuration（勤務時間）

計算ロジックをカプセル化するユーティリティ。Entity フィールドとしては int (分) で保存する。

```java
public record WorkDuration(int minutes) {
    public static WorkDuration calculate(LocalTime clockIn, LocalTime clockOut) {
        int totalMinutes = (int) Duration.between(clockIn, clockOut).toMinutes();
        int breakDeduction = totalMinutes > 360 ? 60 : 0;
        return new WorkDuration(totalMinutes - breakDeduction);
    }

    public int overtimeMinutes() {
        return Math.max(0, minutes - 480);
    }

    public String formatted() {
        return "%dh %02dm".formatted(minutes / 60, minutes % 60);
    }
}
```

## 4. Enum

### Role（権限ロール）

| 値 | 説明 |
|----|------|
| EMPLOYEE | 一般社員 |
| MANAGER | 部門長 |
| ADMIN | 管理者 |

### RequestStatus（申請ステータス）

| 値 | 説明 |
|----|------|
| PENDING | 申請中 |
| APPROVED | 承認済み |
| REJECTED | 却下 |
| CANCELLED | 取り下げ |

## 5. Repository（interface）

| Repository | 主なメソッド |
|-----------|-------------|
| EmployeeRepository | `findByEmail()`, `findByDepartmentAndRole()`, `findAllActive()` |
| DepartmentRepository | `findByName()` |
| AttendanceRepository | `findByEmployeeAndWorkDate()`, `findByEmployeeAndWorkDateBetween()`, `findByWorkDateBetween()` |
| OvertimeRequestRepository | `findByApplicant()`, `findByApplicantDepartmentAndStatus()` |

## 6. Service

| Service | 責務 |
|---------|------|
| AuthService | ログイン認証、ログアウト、アカウントロック管理 |
| AttendanceService | 出退勤打刻、勤務時間計算、勤怠修正 |
| OvertimeRequestService | 残業申請の作成・承認・却下・キャンセル |
| EmployeeService | 社員の CRUD、パスワードリセット、有効/無効化 |

## 7. 依存関係

```
Controller → Service (interface) → Repository (interface) → Entity
                                                           → Value Object
```

- Controller は Service のみ依存（Repository 直接呼び出し禁止）
- Entity は他レイヤーに依存しない
- Service 間の依存は許可する（例: OvertimeRequestService → EmployeeRepository で部門長確認）
