# V0.3 — telefondan başlatılan gerçek geliştirme pilotu
24.12.2026

- UI-01: Türkçe büyük çalışma durumu, progress çubuğu, ana proje ve süre/görev seçimi, belirgin Başlat/Duraklat/Durdur; bağlantı ve bildirim ayarları katlanır. Commit 3553e6989fd0443a6940307f5398a9e4c6ec6296.
- UI-02: Foreground pending/running/paused read-only durum yenileme, 15s (hata 30/60s), app pause halinde yeni ağ polling yok. Önceki güvenli komut kuralları, Keystore, GitHub App kapsamı ve Android periyodik bildirim korunur. Farklı run DONE→DONE olayında bildirim dedup düzeltildi. 25+23+17+32 = 97/97 test. Commit f150d77730c3730976e35a6844213f303f322613.
- UI-03: CI 51628067620, job 159580221056, tüm adımlar SUCCESS. Android 16 API36 emülatörde kurulum/açılış ve yetkilendirmeden Başlat'ın kilitli olması, teknik ayarların kapalı olması doğrulandı. İki ekran görüntüsü gerçek emülatörden incelendi.
- APK build commit bcdce599dd53b2c60627a783ba708fe3cbd20abe; package com.sefa.gorevatolyesi.v03; versionCode 3/versionName 0.3; min SDK26/target SDK36; imza doğrulandı.
- SHA256 f02d745a42cf7b0930bc9c9be82e44b78994662afd75dc3baa0f900d0901c49b; 39545 byte.
- APK artifact 17785856120, UI artifact 17783904321. Artifact ve APK hash eşleşti.
- Ayrı paket; V0.2 ve main değişmedi. Telefon V0.3 için GitHub'ı yeniden yetkilendirebilir. Fiziksel telefon, canlı yeni sürüm durum yenileme ve kilit ekranı bildirimleri kullanıcı testi bekler. Android periyodik arka plan kontrolü anlık push değildir.
- İzinler yalnız Internet, network state ve bildirim; kod yazma sadece ayrı v03 aday dalında. GitHub App yetkisi, gerçek projeler, ücret/kredi, yayın ve merge değişmedi.

[CI sonucu](https://github.com/sedathut-sys/mini-uygulama-atolyesi/actions/runs/51628067620)
