# Unit of Work 分割 — 勤怠管理アプリ

## 設計方針

- **2人で分割**: 基盤をペアで作った後、ドメイン境界で綺麗に2分割
- **結合を前提に設計**: 認証・Security 設定は基盤に含め、各 Unit は「パッケージ追加」だけで合流できる
- **Vertical Slice**: 各 Unit は Backend + Frontend を含み単独デモ可能

## 全体構成

```
Phase A (ペア, 1h)
┌──────────────────────────────────────────────────────┐
│  Unit 0: 共通基盤 + 認証                               │
│                                                      │
│  - Spring Boot / Next.js プロジェクト作成              │
│  - 全テーブル Flyway マイグレーション                   │
│  - 全 Entity / Enum / Repository                     │
│  - 認証 (login/logout/me)                            │
│  - Security 設定 (認可ルール確定)                      │
│  - エラーハンドリング                                  │
│  - Frontend: ログイン画面 + 認証ガード + レイアウト     │
└────────────────────────┬─────────────────────────────┘
                         │
Phase B (2人並列, 各2h)
            ┌────────────┴────────────┐
            ▼                         ▼
┌────────────────────────┐  ┌────────────────────────┐
│  Unit 1: 開発者A        │  │  Unit 2: 開発者B        │
│  社員管理 + 残業申請     │  │  打刻 + 勤怠管理        │
│                        │  │                        │
│  Backend:              │  │  Backend:              │
│   employee/ パッケージ   │  │   attendance/ パッケージ │
│   overtime/ パッケージ   │  │                        │
│                        │  │  Frontend:             │
│  Frontend:             │  │   打刻画面 (/)          │
│   社員管理画面          │  │   勤怠一覧画面          │
│   残業申請画面          │  │   勤怠管理画面(管理者)   │
│   残業承認画面(部門長)   │  │                        │
└────────────┬───────────┘  └────────────┬───────────┘
             │                            │
Phase C (ペア, 1h)
             └────────────┬───────────────┘
                          ▼
              ┌────────────────────────┐
              │  結合 + E2E 確認        │
              │                        │
              │  - git merge           │
              │  - 統合テスト実行        │
              │  - 画面間遷移の確認      │
              │  - ナビゲーション最終調整 │
              └────────────────────────┘
```

## タイムライン（全4時間）

| 時間 | Phase | 内容 | 担当 |
|------|-------|------|------|
| 0:00〜1:00 | A | Unit 0: 共通基盤 + 認証 | ペア |
| 1:00〜3:00 | B | Unit 1: 社員管理 + 残業申請 | 開発者A |
| 1:00〜3:00 | B | Unit 2: 打刻 + 勤怠管理 | 開発者B |
| 3:00〜4:00 | C | 結合 + 統合テスト + デモ確認 | ペア |

## なぜこの分割で結合がスムーズか

| 懸念 | 解決策 |
|------|--------|
| Security 設定の競合 | Unit 0 で全エンドポイントの認可ルールを確定済み。Unit 1/2 は Controller 追加のみ |
| Entity の競合 | 全 Entity を Unit 0 で作成済み。Unit 1/2 はServiceとControllerのみ追加 |
| Flyway の番号衝突 | Unit 0 で全マイグレーション投入済み |
| Frontend の共通部分 | レイアウト/ナビ/認証ガード/API クライアントは Unit 0 で確定 |
| マージコンフリクト | 触るファイルが完全に分離（下表参照） |

## ファイル分離マトリクス

| ディレクトリ/ファイル | Unit 0 | Unit 1 (A) | Unit 2 (B) |
|---------------------|:------:|:----------:|:----------:|
| `config/SecurityConfig.java` | 作成・確定 | 触らない | 触らない |
| `domain/employee/` | Entity + Repo | Service + Controller | 触らない |
| `domain/department/` | Entity + Repo | Controller | 触らない |
| `domain/attendance/` | Entity + Repo | 触らない | Service + Controller |
| `domain/overtime/` | Entity + Repo | Service + Controller | 触らない |
| `common/` | 全部 | 触らない | 触らない |
| `frontend/app/login/` | 作成 | 触らない | 触らない |
| `frontend/app/employees/` | — | 作成 | — |
| `frontend/app/overtime-requests/` | — | 作成 | — |
| `frontend/app/(home)/` | — | — | 作成 |
| `frontend/app/attendances/` | — | — | 作成 |
| `frontend/components/Navigation.tsx` | 作成（全リンク定義） | 触らない | 触らない |

**触るファイルが重ならない → マージは fast-forward に近い形で完了する**

## ブランチ戦略

```
main
 └── feat/unit-0-foundation  (ペアで作業 → main にマージ)
      ├── feat/unit-1-employee-overtime  (開発者A)
      └── feat/unit-2-attendance         (開発者B)
                     ↓ 両方完了後
              main にマージ（Phase C）
```

## Unit 一覧

- [Unit 0: 共通基盤 + 認証](unit_0_foundation.md)
- [Unit 1: 社員管理 + 残業申請・承認](unit_1_employee_overtime.md)
- [Unit 2: 打刻 + 勤怠管理](unit_2_attendance.md)
