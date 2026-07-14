# Unit 2: 打刻 + 勤怠管理

## 目的

出退勤を打刻し、勤務時間が自動計算される。管理者が勤怠を確認・修正できる。

## Phase / 担当

**Phase B** — 開発者 B（2h、Unit 1 と並列）

## 依存

- Unit 0（全 Entity, Repository, 認証, Security, エラーハンドリング）

## ユーザーストーリー

- CLK-1, CLK-2, CLK-3, CLK-4（打刻）
- CALC-1, CALC-2（勤務時間計算）
- ADM-1, ADM-2（勤怠管理）

## API

| メソッド | パス | 説明 |
|---------|------|------|
| POST | /api/attendances/clock-in | 出勤打刻 |
| POST | /api/attendances/clock-out | 退勤打刻 |
| GET | /api/attendances/today | 当日の勤怠 |
| GET | /api/attendances?year={}&month={} | 月別一覧 |
| GET | /api/admin/attendances?year={}&month={}&employeeId={}&departmentId={} | 全社員一覧 |
| PUT | /api/admin/attendances/{id} | 勤怠修正 |
| POST | /api/admin/attendances | 勤怠追加登録 |

## Backend 実装

### パッケージ: `domain/attendance/`（追加ファイル）

- `AttendanceService` (interface)
- `AttendanceServiceImpl`
- `AttendanceController` (/api/attendances)
- `AdminAttendanceController` (/api/admin/attendances)
- `dto/` — AttendanceResponse, MonthlyAttendanceResponse, AttendanceModifyRequest, AttendanceCreateRequest

### ビジネスロジック

| ルール | 実装箇所 |
|--------|---------|
| 出勤は1日1回 (BR-5) | AttendanceService.clockIn |
| サーバー時刻を使用 (BR-6) | AttendanceService.clockIn/clockOut |
| 6h超で休憩1h控除 (BR-2) | WorkDuration.calculate (Unit 0 で定義済み) |
| 残業 = 実働 - 8h (BR-3) | WorkDuration.overtimeMinutes (Unit 0 で定義済み) |
| 日またぎは出勤日に帰属 (BR-7) | AttendanceService.clockOut |
| 修正時に再計算 | AttendanceService.modify |

## Frontend 実装

### S-2: 打刻画面 (`/` — ホーム)

- `ClockButton` — 出勤/退勤ボタン（状態で活性切替）
- `TodayStatus` — 当日の出勤時刻/退勤時刻/勤務時間/残業時間
- 現在時刻のリアルタイム表示

### S-3: 勤怠一覧画面 (`/attendances`)

- `MonthSelector` — 年月切り替え（前月/次月ボタン）
- `AttendanceTable` — 日別勤怠テーブル
- 月合計行（勤務時間合計/残業時間合計）
- 未打刻・休日のマーキング

### S-6: 勤怠管理画面 (`/admin/attendances`)

- 全社員勤怠一覧 + 部署/社員名フィルター
- 未打刻・異常のハイライト
- `AttendanceEditDialog` — 修正モーダル（出勤/退勤時刻 + 理由必須）

## テスト

| 種別 | 対象 |
|------|------|
| Service 単体 | clockIn — 正常/重複打刻エラー |
| Service 単体 | clockOut — 正常/未出勤エラー/計算結果 |
| Service 単体 | modify — 時刻修正 + 再計算/理由必須 |
| Service 単体 | getMonthly — 月間データ取得 |
| Controller (@WebMvcTest) | AttendanceController — 打刻/一覧 |
| Controller (@WebMvcTest) | AdminAttendanceController — 修正/追加/ADMIN権限 |
| 統合 (@SpringBootTest) | 出勤→退勤→一覧で時間確認 |
| Frontend (Vitest) | ClockButton 状態制御、AttendanceTable 表示 |

### 計算テストケース

| 出勤 | 退勤 | 勤務(分) | 残業(分) | 備考 |
|------|------|:--------:|:--------:|------|
| 09:00 | 18:00 | 480 | 0 | 標準 |
| 09:00 | 20:00 | 600 | 120 | 残業2h |
| 09:00 | 14:00 | 300 | 0 | 5h (休憩控除なし) |
| 09:00 | 15:00 | 360 | 0 | ちょうど6h (控除なし) |
| 09:00 | 15:01 | 301 | 0 | 6h1m (控除あり) |
| 08:00 | 22:00 | 780 | 300 | 長時間勤務 |

## 完了条件

- [ ] ブラウザで出勤→退勤→勤務時間表示のデモが可能
- [ ] 重複打刻が防止される
- [ ] 上記全計算ケースが正しい
- [ ] 管理者が修正すると再計算される
- [ ] 月別一覧が正しく表示される
- [ ] 全テスト GREEN

## 結合時の注意

- `SecurityConfig` は触らない（Unit 0 で確定済み）
- Navigation も触らない（Unit 0 で全リンク定義済み）
- 追加するファイルは `domain/attendance/`, `frontend/app/(home)/`, `frontend/app/attendances/`, `frontend/app/admin/attendances/` 配下のみ
