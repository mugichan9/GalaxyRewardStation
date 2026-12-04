# Galaxy Reward Station

Xperia 5 SO-01M / Android 11 向けのポイ活・懸賞管理アプリの初期ソースです。

## 現在の実装
- 日本語のダークテーマUI
- ホーム：登録済みポイント換算額・ポイント数・最近の記録・懸賞件数
- ポイント記録：サービス名、ポイント数、円換算額、メモの登録・削除
- 懸賞管理：懸賞名、主催者、賞品、応募URL、締切、メモの登録・編集・削除
- 懸賞ステータス変更（未応募 → 応募済み → 当選 → 落選 → 未応募）
- 懸賞URLをタップしてブラウザで開く
- Roomデータベースによる端末内保存
- 懸賞編集時に応募ステータスを維持
- 日付入力の全体一致チェック（余分な文字列を許容しない）
- ポイント数・円換算額の負数入力を防止
- GitHub ActionsによるAPKビルドワークフローを追加
- 締切日を yyyy-MM-dd 形式で厳密に読み取る

## 動作環境
- Windows 11
- JDK 17
- Android SDK Platform 35
- Android Gradle Plugin 8.9.2
- Gradle 8.11.1
- Kotlin 2.1.20
- 実機：Xperia 5 SO-01M / Android 11（API 30）
- minSdk 26 / targetSdk 35

## APKのビルド

### GitHub Actionsを使う方法（Gradleを手動導入しない方法）
1. ZIPを展開し、中の `GalaxyRewardStation` フォルダの**中身**（`app`、`build.gradle.kts`、`.github` など）をGitHubリポジトリのルートへアップロードします。
2. GitHubリポジトリの `Actions` タブを開き、`Build Android APK` を選択します。
3. `Run workflow` を実行します。
4. 成功した実行結果の `Artifacts` から `GalaxyRewardStation-debug-apk` をダウンロードします。
5. ZIPを展開すると `app-debug.apk` が入っています。スマートフォンへ転送してインストールしてください。

このワークフローはGitHub上でビルドするため、利用者のPCにGradleを手動導入する必要はありません。GitHubアカウントとリポジトリへのソースアップロード操作は必要です。ワークフローはまだGitHub上で実行していないため、APK生成成功を保証するものではありません。

### Windows PCで直接ビルドする方法
このZIPにはGradle Wrapperが含まれていません。Windows PCにGradle 8.11.1とJDK 17を用意し、Android SDKの場所を設定したうえで、プロジェクトのルートで次を実行してください。

```powershell
gradle assembleDebug
```

成功時のAPK：
`app\build\outputs\apk\debug\app-debug.apk`

Android Studioを利用する場合は、プロジェクトフォルダを開いてGradle同期を行い、Build > Build Bundle(s) / APK(s) > Build APK(s) を選択します。Gradle Wrapperがないため、Android Studio側でGradle 8.11.1を利用する設定が必要です。

## 現時点の未実装・未検証事項
- この作業環境にはAndroid SDK、Gradle、ネットワーク接続がなく、APKのビルド・実機テストは未実施です。
- ポイント記録は手入力です。各ポイ活サービスの残高とは自動連携しません。
- ポイント交換履歴を独立した取引種別として記録する機能は未実装です。
- 締切のバックグラウンド通知、外部懸賞情報の自動収集、収益グラフ、CSV出力、バックアップは次の開発段階です。
- 懸賞への自動応募や広告クリックの自動化は行いません。
- 円換算額はユーザーが入力した記録値であり、実際の残高を保証しません。
