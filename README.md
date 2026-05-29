# 👶 TumbuhKembang - Premium Child Growth & Development Tracker

[![Platform](https://img.shields.io/badge/Platform-Android%20Native-green.svg?style=flat-square)](https://developer.android.com)
[![Language](https://img.shields.io/badge/Language-Java-orange.svg?style=flat-square)](https://www.oracle.com/java/)
[![Framework](https://img.shields.io/badge/Framework-Material%20Design%203-blue.svg?style=flat-square)](https://material.io/blog/material-3-android)
[![Database](https://img.shields.io/badge/Database-Room%20%2B%20Firestore-red.svg?style=flat-square)](https://developer.android.com/training/data-storage/room)

**TumbuhKembang** adalah aplikasi Android Native premium yang dirancang khusus untuk membantu orang tua memantau tumbuh kembang anak secara presisi, ilmiah, dan modern. Aplikasi ini mengintegrasikan standar kesehatan nasional Indonesia (**SDIDTK**) dan standar imunisasi anak rekomendasi **IDAI (Ikatan Dokter Anak Indonesia) 2024** ke dalam antarmuka pengguna (UI/UX) berkelas tinggi yang sangat intuitif dan responsif.

> [!NOTE]
> Proyek ini menggunakan arsitektur **Hybrid Cloud-Local** yang canggih, menggabungkan kecepatan & keamanan penyimpanan lokal Room Database dengan kemudahan sinkronisasi data profil secara real-time menggunakan Firebase Cloud Services.

---

## ✨ Fitur Utama

Aplikasi TumbuhKembang dirancang dengan empat pilar fitur utama yang saling terintegrasi:

### 1. 📊 Interactive Growth Tracker (Tumbuh - KMS)
* Memantau perkembangan fisik anak meliputi **Berat Badan (BB)**, **Tinggi/Panjang Badan (TB)**, dan **Lingkar Kepala (LK)**.
* Visualisasi grafik perkembangan Kartu Menuju Sehat (KMS) interaktif menggunakan library **MPAndroidChart** yang dihiasi dengan warna tema dinamis.
* Grafik mendukung penyesuaian otomatis untuk mendeteksi status gizi anak secara visual dengan garis pemandu standar deviasi.

### 2. 🧩 Development Milestone Checklist (Kembang - SDIDTK)
* Daftar centang (checklist) tahap perkembangan anak berbasis umur yang disesuaikan secara dinamis.
* Kuesioner berpatokan pada standar **SDIDTK (Simulasi, Deteksi, dan Intervensi Dini Tumbuh Kembang)** untuk memantau kemampuan motorik kasar, motorik halus, bicara/bahasa, dan kemandirian sosial anak.
* Indikator progres presentase yang estetik pada setiap fase umur anak.

### 3. 💉 Immunization Timeline Scheduler (Imunisasi IDAI 2024)
* Jadwal imunisasi lengkap berdasar rekomendasi jadwal terbaru **IDAI 2024**.
* Garis waktu (*timeline vaccine list*) interaktif yang memandu orang tua dalam memberikan vaksinasi tepat waktu dari lahir hingga usia remaja.
* Fitur centang status imunisasi yang secara instan memperbarui catatan kesehatan anak.

### 4. 🖨️ Premium PDF Report Generator (Cetak PDF)
* Menghasilkan laporan rekam medis tumbuh kembang anak secara asinkron dalam berkas PDF 6 halaman yang sangat rapi dan profesional.
* Mengintegrasikan native Android *Share Intent* untuk memudahkan orang tua membagikan laporan PDF tersebut langsung ke dokter spesialis anak via WhatsApp, Email, atau mencetaknya secara langsung.

### 5. 🔑 Premium Auth & Cloud Synchronization
* Sistem otentikasi ganda yang aman: **Google Sign-In** sekali ketuk dan pendaftaran standar **Email & Password** dengan proteksi enkripsi sandi.
* Sinkronisasi data profil anak terpusat menggunakan **Cloud Firestore** secara real-time.

---

## 🎨 Sistem Desain & Estetika (UI/UX Premium)

TumbuhKembang didesain menggunakan pedoman **Material Design 3** modern untuk menghasilkan impresi pertama yang memukau:
* **Palette Sage Green Premium:** Nuansa hijau sage yang menenangkan, dipadukan dengan aksen warna HSL yang harmonis untuk memberikan kesan ramah keluarga dan sangat bersih.
* **Anti Card-Clipping & Outline Solid:** Seluruh kartu (cards) memiliki margin luar yang seimbang (`4dp` s.d `6dp`) dengan stroke solid `1dp` untuk memastikan bayangan kartu tampak melayang mewah tanpa terpotong (*no clipping*).
* **Dukungan Dark Mode Sejati:** Peralihan tema gelap otomatis yang elegan (latar belakang redup `#121212` dengan kontras teks dan grafik KMS yang disesuaikan khusus untuk kenyamanan mata di malam hari).
* **Premium Navigation:** Desain Bottom Navigation Material 3 setinggi `80dp` yang ramping sehingga label nama menu tidak akan pernah tertutup oleh pil seleksi aktif.

---

## 🛠️ Stack Teknologi & Arsitektur

* **Core Language:** Java (Android Native)
* **Architecture:** MVVM Pattern (Model-View-ViewModel) terstruktur dengan clean code
* **Dependency Injection:** Dagger Hilt (untuk manajemen dependensi yang modular dan mudah diuji)
* **Database Lokal (Offline-First):** Room Database dengan dukungan SQLCipher untuk enkripsi data medis lokal demi menjaga kerahasiaan data anak.
* **Layanan Cloud (Online):** 
  * **Firebase Auth** (Autentikasi sesi aktif awan)
  * **Cloud Firestore** (Database dokumen profil terdistribusi dengan aturan keamanan ketat)
  * **Google Play Services Auth** (Integrasi API Google Sign-In)
* **Library Tambahan:**
  * **MPAndroidChart** (Visualisasi grafik tumbuh kembang)
  * **Glide** (Pemuatan & kompresi foto anak yang super cepat)
  * **ViewBinding** (Menggantikan `findViewById` tradisional untuk mencegah *null pointer exception* pada UI)

---

## 🔒 Aturan Keamanan Firestore (Security Rules)

Proyek ini telah dikonfigurasi dengan aturan keamanan awan tingkat tinggi pada Firestore sejak hari pertama pengembangan untuk menjamin privasi data pengguna:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

> [!IMPORTANT]
> Dengan aturan ini, server Google secara ketat membatasi akses berkas profil. Pengguna A sama sekali tidak memiliki izin teknis untuk membaca atau mengedit berkas profil Pengguna B.

---

## 🚀 Cara Menjalankan & Menguji Proyek Secara Lokal

### Prasyarat
1. Android Studio (Versi Koala atau yang lebih baru)
2. Android SDK 26 (Android 8.0) atau lebih tinggi
3. Akun Firebase aktif

### Langkah Instalasi

1. **Clone Repositori ini:**
   ```bash
   git clone https://github.com/anangapriyanto/tumbuh-kembang-tracker.git
   cd tumbuh-kembang-tracker
   ```

2. **Buka Proyek di Android Studio:**
   * Pilih menu **File > Open**, lalu arahkan ke direktori hasil kloning di atas.
   * Tunggu Gradle menyelesaikan proses sinkronisasi awal proyek.

3. **Hubungkan ke Firebase Anda:**
   * Daftarkan aplikasi Android dengan nama paket `com.tumbuhkembang` di Firebase Console Anda.
   * Daftarkan SHA-1 debug laptop Anda (dapatkan melalui menu Gradle $\rightarrow$ `app` $\rightarrow$ `signingReport` di Android Studio).
   * Aktifkan layanan **Authentication (Email & Google Sign-In)** dan **Cloud Firestore (Test Mode/Rules di atas)** di Firebase Console.
   * Unduh file `google-services.json` asli milik Anda, lalu letakkan di folder `/app` proyek Anda:
     ```text
     tumbuh-kembang-tracker/app/google-services.json
     ```

4. **Jalankan Aplikasi:**
   * Hubungkan HP Android atau aktifkan Emulator Android Studio.
   * Klik tombol hijau **Run App** (ikon Play) di Android Studio Anda!

---

## 📝 Kontribusi & Lisensi

Proyek ini dibuat dan dikembangkan secara mandiri oleh **Anang Apriyanto** sebagai portofolio pengembangan aplikasi Android Native berkualitas tinggi dengan standar arsitektur industri. 

Seluruh kontribusi, kritik, dan saran perbaikan arsitektur sangat disambut baik melalui menu *Pull Request* atau *Issue* di repositori ini.

---

*“Pantau pertumbuhan si kecil dengan cinta dan teknologi ilmiah terbaik bersama TumbuhKembang.”* ❤️
