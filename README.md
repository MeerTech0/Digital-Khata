# Digital Khata

Kirana store ledger — udhaar/jama ka poora hisaab, offline-first.
**Digital Khata By Sameer · Created by Onyz Team.**

Har udhaar safe, har customer ka balance turant.

## Build

```bash
./gradlew :app:assembleRelease   # app/build/outputs/apk/release/app-release.apk
```

## Backup

Supabase Edge Function `khata-backup` — phone + PIN hash se cloud backup/restore.
Khata 100% offline chalta hai; backup sirf data safe rakhne ke liye hai.
