# 操作対応の編成プレビュー

現在の `sdc02.zip` は本編とギルド編成用のフォントを収録しています。編成プレビューには `sdc02.preview.guild.details` 対応の JAR を使用してください。今回のパックは SDC02 の未コミットの変更を含むため、`resource-pack.json` にビルド元の基点を `source_base_commit` として記録しています。

以下は旧版 v0.4.1 の記録です。現在のパックへの手動統合は不要です。

# 旗手の編成プレビュー

`/sdc02-mockup` 用の素材です。配布用の `sdc02.zip` には通常の戦術画面とプレビューの両方を収録しています。

枠、アイコン、黒い下地、Mini フォントの補正値の順に重ねます。変更する場合は JDK 25 と Noto Sans CJK JP を用意し、このディレクトリで `java -Djava.awt.headless=true Render.java` を実行してください。パックへ追加する際は `pack` の中で `zip -r ../../sdc02.zip assets` を実行し、配布用ハッシュと resource-pack.json も更新します。

制作範囲は 630×390 px です。下端の透明な 6 行を含めて 210×18 px の画像を横 3 枚、縦 22 段に分け、Dialog で各 105×9 GUI px として表示します。
