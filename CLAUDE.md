# Galaxy Reward Station

## Project
ポイ活・懸賞情報を管理するAndroidアプリ。

## Environment
- Windows 11
- Kotlin
- Jetpack Compose / Material 3
- Room Database
- WorkManager（後続フェーズ）
- Minimum SDK: 26
- Target device: Xperia 5 SO-01M
- Android 11 / API 30

## Architecture
- MVVM
- Room DAO / Repositoryを通じた永続化
- Kotlin Coroutines / StateFlow
- Jetpack Compose

## Rules
- 日本語UI、ダークテーマを基本とする。
- ポイント管理と懸賞管理を同等に優先する。
- サンプルの収益を実際の収益として表示しない。
- 各サービスの広告クリック・応募・ポイント交換を自動化しない。
- パスワードや認証情報を保存しない。
- オフラインでも登録済みデータを参照・編集できるようにする。
- Android 11実機での互換性を維持する。

## Next milestones
1. 締切通知（WorkManager）
2. 懸賞情報の公開RSS等からの候補収集（自動応募はしない）
3. 月別・サービス別の収益集計
4. データのバックアップ・CSV出力
