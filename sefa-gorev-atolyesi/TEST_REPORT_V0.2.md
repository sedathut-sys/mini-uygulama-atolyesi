# Sefa Görev Atölyesi V0.2 — aday doğrulama
24.12.2026

- 25/25 yeni kontrol protokolü, 23/23 v0.1 kuyruk ve 17/17 sunucu durum motoru: 65/65.
- GitHub Actions run 51622868008 başarıyla tamamlandı. Android 16/API 36 emülatör kurulumu, açılışı ve yetkilendirilmemiş Başlat düğmesinin kapalı olması başarılı.
- APK build commit a8b023d1610e184c1250bc22c503b6a911440376; package com.sefa.gorevatolyesi.v02; Android min 26/target 36, test imzası doğrulandı.
- SHA-256 56dba15abe7aa9e7532ca24e5db7b4deff68820b4acca0b8546a0d8383a9f8f0; 34901 byte.
- Android izinleri: Internet, network state, bildirim. Erişilebilirlik, ekran kontrolü, sürekli foreground servis yok.
- Kullanıcı onayıyla ayrı Private kontrol deposu ve yalnız ona bağlı GitHub App kuruldu. App Contents/Metadata read, PR read/write; başka özel proje deposu erişimi yok. Resmî cihaz yetkilendirmesi, kısa ömürlü token ve Android Keystore koruması. Özel PR üzerinden gerçek olay alındı ve durum dosyasına doğrulanmış test ACK yazıldı.
- Fiziksel telefonun GitHub uygulama yetkilendirmesi, Başlat ile üç zararsız görevin pilot yürütümü ve ekran kilitliyken Android bildiriminin alınması henüz doğrulanmadı. Gerçek üretim projeleri eklenmedi; yönetmenlik planı olmadan otomatik çalıştırılmaz.
- Tek pilot alıcı açık; olay çalışma sınırları geçerli (deneyde en çok 2 otomatik uyanma/saat). 5 saat/89 görev üst sınır hedefidir, kesintisiz çalışma veya görev sayısı garantisi değildir. Arka plan bildirimleri Android zamanlamasına bağlı, 15 dk asgari periyodik eşitleme; anlık push değil.

[CI](https://github.com/sedathut-sys/mini-uygulama-atolyesi/actions/runs/51622868008)
