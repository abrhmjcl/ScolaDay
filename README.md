# ScolaDay — Daily Plan, Quick Diary & Academic Task Notes

**ScolaDay** adalah aplikasi Android berbasis **Kotlin** dan **XML Layout** untuk membantu mahasiswa mencatat rencana harian (*Daily Plan*), jurnal singkat (*Quick Diary*), serta tugas kuliah (*Academic Task*) secara terpisah dalam satu aplikasi yang ringan, rapi, dan terhubung langsung ke database **MySQL** melalui **REST API PHP**.

---

## 1. Latar Belakang, Tujuan & Keunggulan

### Latar Belakang & Tujuan
Jadwal kegiatan sehari-hari dan tugas kuliah mahasiswa sering kali tercecer karena dicatat di tempat terpisah, sehingga tenggat (*deadline*) tugas penting mudah terlewat. **ScolaDay** hadir untuk menggabungkan pencatatan rencana harian dan pengingat tugas kuliah dalam satu aplikasi yang sederhana dan tersimpan terpusat di database MySQL.

### Keunggulan & Rencana Pengembangan
* **Pemisahan Konteks Jelas:** Catatan harian (`Daily`) dan tugas kuliah (`Academic`) dipisahkan ke dua tab berbeda yang dapat digeser (*swipe*), lengkap dengan filter masing-masing agar tidak tercampur.
* **Penanda Visual Fokus:** Tugas kuliah bertingkat prioritas `Urgent` otomatis diberi badge warna **Amber** mencolok agar cepat terlihat, dan lampiran gambar otomatis berubah menjadi hitam-putih (*grayscale* `ColorMatrix`) saat item dicentang selesai.
* **Siap Dikembangkan Lebih Lanjut:** Karena penyimpanan data terpisah di backend PHP & MySQL, aplikasi ini mudah dikembangkan ke depannya untuk fitur login akun user ke database, notifikasi pengingat otomatis sebelum *deadline*, kolaborasi tugas kelompok, maupun migrasi ke hosting online.

---

## 2. Identitas Kelompok & Pembagian Kerja

| Keterangan | Detail |
| :--- | :--- |
| **Nama Aplikasi** | ScolaDay |
| **Package Name** | `com.bpjs.scoladay` |
| **Kelompok** | `BPJS` |
| **Mata Kuliah** | Native Mobile Programming (`1604C052` — Gasal 2026/2027) |
| **Institusi** | Teknik Informatika, Universitas Surabaya (UBAYA) |

### Anggota Kelompok & Pembagian Tugas

| Nama Mahasiswa | NRP | Tanggung Jawab Utama |
| :--- | :---: | :--- |
| **Abraham Jeconiah Loasari** | `160424126` | Setup project Gradle/Manifest, data model `@Parcelize` (`Note`), skema MySQL (`scoladaydb.sql`), 4 endpoint API PHP (`getnotes.php`, `insertnote.php`, `editnote.php`, `deletenote.php`), dan `IntroActivity` |
| **Geraldine Steny Lae** | `160424108` | Design system & tema Material 3 (`colors.xml`, `themes.xml`, `strings.xml`, `drawable/*`), `activity_main.xml`, `note_card.xml`, `NoteAdapter.kt`, `ViewPagerAdapter.kt`, serta 3 fragment (`DailyFragment`, `AcademicFragment`, `ProfileFragment`) |
| **Elgift Antonio Mananti** | `160424111` | `AddNoteFragment` (dialog tambah/edit adaptif Daily & Academic), `NoteDetailActivity` (detail, edit, hapus `AlertDialog`, share `ACTION_SEND`), array filter `NoteData.kt`, serta integrasi penuh `MainActivity.kt` |

---

## 3. Cara Instalasi & Menjalankan di Laptop

### Prasyarat
* Git
* Android Studio dengan Android SDK (`compileSdk 34`, `targetSdk 34`, `minSdk 24` / Android 7.0 Nougat ke atas, Java 11, AGP `8.3.0`, Kotlin `2.1.0`)
* XAMPP (Apache, PHP, dan MySQL)

### Langkah Instalasi

1. **Clone repositori**
   ```bash
   git clone https://github.com/abrhmjcl/ScolaDay.git
   cd ScolaDay
   ```

2. **Setup backend PHP dan database di XAMPP**
   * Jalankan **XAMPP Control Panel**, lalu aktifkan **Apache** dan **MySQL**.
   * Salin seluruh file PHP di dalam folder `database/` (`getnotes.php`, `insertnote.php`, `editnote.php`, `deletenote.php`) ke direktori web root XAMPP dengan nama folder `scoladay`:
     * Windows: `C:\xampp\htdocs\scoladay\`
     * macOS: `/Applications/XAMPP/htdocs/scoladay/`
     * Linux: `/opt/lampp/htdocs/scoladay/`
   * Buka `http://localhost/phpmyadmin`, masuk ke tab **Import**, lalu pilih `database/scoladaydb.sql` dan jalankan. Script ini otomatis membuat database `scoladaydb`, tabel `notes`, beserta 6 data contoh awal (*Daily* & *Academic*).
   * Uji di browser dengan membuka `http://localhost/scoladay/getnotes.php`. Jika muncul JSON `"result":"SUCCESS"`, backend siap digunakan.

3. **Cek alamat server pada aplikasi Android**
   * Buka proyek `ScolaDay` di Android Studio dan tunggu hingga **Gradle Sync** selesai.
   * Endpoint server sudah dikonfigurasi di 4 file berikut (`MainActivity.kt`, `NoteAdapter.kt`, `AddNoteFragment.kt`, dan `NoteDetailActivity.kt`):
     * **Untuk Android Emulator:** biarkan `http://10.0.2.2/scoladay/...` (otomatis mengarah ke `localhost` laptop).
     * **Untuk HP Fisik:** sambungkan laptop dan HP ke jaringan WiFi/hotspot yang sama, cek IPv4 laptop (`ipconfig` di Windows atau `ip a` / `ifconfig` di Linux/macOS), lalu ubah `10.0.2.2` ke alamat IP tersebut (misalnya `http://192.168.1.10/scoladay/...`).

4. **Build dan jalankan aplikasi**
   * Pilih Emulator atau perangkat Android (`API 24+`), lalu klik **Run 'app'** (`Shift + F10`) atau jalankan dari terminal:
     ```powershell
     # Windows
     .\gradlew.bat installDebug

     # macOS / Linux
     ./gradlew installDebug
     ```

---

## 4. Arsitektur, Fitur Wajib & Struktur Proyek

Aplikasi dibangun menggunakan **100% Kotlin + XML Layout** dengan **ViewBinding**, mengikuti materi perkuliahan Week 1–14:

1. **Multi-Activity & SharedPreferences:**
   * `IntroActivity`: Halaman onboarding pengisian nama lengkap dan tanggal lahir (`DatePickerDialog`) yang disimpan ke `SharedPreferences` (`Context.MODE_PRIVATE`), serta mendukung mode edit profil (`EDIT_MODE`).
   * `MainActivity`: Halaman utama aplikasi dengan `MaterialToolbar`, `ViewPager2`, `BottomNavigationView`, dan `FloatingActionButton`.
   * `NoteDetailActivity`: Halaman detail catatan penuh yang menerima objek `Note` (`@Parcelize` / `Parcelable`) melalui `BundleCompat.getParcelable`.
2. **Fragment, ViewPager2 & Bottom Navigation:**
   * Menggunakan 3 fragment (`DailyFragment`, `AcademicFragment`, `ProfileFragment`) yang diatur oleh `ViewPagerAdapter` (`FragmentStateAdapter`).
   * Sinkronisasi dua arah antara swipe halaman (`registerOnPageChangeCallback`) dan menu bawah (`setOnItemSelectedListener`). Saat tab `Profile` aktif, tombol tambah (`+`) otomatis disembunyikan.
3. **RecyclerView, MaterialCardView, Picasso & ColorMatrix:**
   * Daftar catatan dirender menggunakan `RecyclerView` dan `MaterialCardView` (`note_card.xml`) melalui `NoteAdapter`.
   * Lampiran foto dari URL dimuat menggunakan `Picasso` (`Picasso.Builder`). Saat kotak centang selesai diaktifkan, warna teks diredupkan dan foto otomatis diubah menjadi hitam-putih menggunakan `ColorMatrix` (`setSaturation(0f)`), lalu dikembalikan normal lewat `clearColorFilter()` jika status dibatalkan.
4. **Komponen UI (Form, Filter & Dialog):**
   * **Filter `Spinner`:** `DailyFragment` menyaring catatan berdasarkan waktu (`Semua`, `Morning`, `Afternoon`, `Evening`); `AcademicFragment` menyaring berdasarkan mata kuliah (`NoteData.academicFilters`).
   * **Modal Adaptif (`AddNoteFragment` / `DialogFragment`):** Satu dialog fleksibel untuk mode *Add Daily Plan*, *Add Academic Task*, dan *Edit Catatan* yang memuat `TextInputLayout`, `EditText`, `Spinner`, `RadioGroup`/`RadioButton`, `CheckBox`, `DatePickerDialog` (`endIconMode="custom"`), serta preview gambar URL saat tombol `Enter` ditekan (`setOnKeyListener`).
   * **Dialog & Feedback:** Konfirmasi hapus memakai `AlertDialog.Builder`, dan tombol info pada `MaterialToolbar` menampilkan ringkasan jumlah aktif/selesai melalui `Snackbar`.
5. **Web Service & JSON:**
   * Komunikasi dengan backend PHP memakai `Volley` (`StringRequest` method `POST` dengan override `getParams()`), parsing menggunakan `JSONObject` dan `Gson` (`TypeToken`).
6. **Implicit Intent:**
   * Fitur bagikan ringkasan progress belajar (`ProfileFragment`) dan bagikan detail catatan (`NoteDetailActivity`) menggunakan `Intent.ACTION_SEND` + `Intent.createChooser`, serta deklarasi `<intent-filter>` `ACTION_VIEW` pada `NoteDetailActivity` di `AndroidManifest.xml`.

### Struktur Direktori

```text
ScolaDay/
├── app/src/main/
│   ├── AndroidManifest.xml
│   ├── java/com/bpjs/scoladay/
│   │   ├── IntroActivity.kt
│   │   ├── MainActivity.kt
│   │   ├── NoteDetailActivity.kt
│   │   ├── DailyFragment.kt
│   │   ├── AcademicFragment.kt
│   │   ├── ProfileFragment.kt
│   │   ├── AddNoteFragment.kt
│   │   ├── NoteAdapter.kt
│   │   ├── ViewPagerAdapter.kt
│   │   ├── Note.kt
│   │   └── NoteData.kt
│   └── res/
│       ├── drawable/                    # badge_teal, badge_amber, badge_gray, spinner_bg, ikon baseline_*_24
│       ├── layout/                      # activity_intro, activity_main, activity_note_detail, note_card, fragment_*
│       ├── menu/                        # bottom_navigation_menu.xml, toolbar_menu.xml
│       ├── values/                      # colors.xml, strings.xml, themes.xml
│       └── values-night/                # themes.xml
├── database/
│   ├── scoladaydb.sql
│   ├── getnotes.php
│   ├── insertnote.php
│   ├── editnote.php
│   └── deletenote.php
├── build.gradle.kts
├── gradle/libs.versions.toml
└── README.md
```

---

## 5. Design System (`colors.xml` & Tema Material 3)

Tampilan aplikasi menggunakan tema `Theme.ScolaDay` (`Theme.Material3.Light.NoActionBar`) dengan **Deep Teal** sebagai warna utama dan **Warm Amber** sebagai aksen visual:

| Token Warna (`colors.xml`) | Kode Hex | Kegunaan |
| :--- | :---: | :--- |
| `teal_primary` | `#0E4D55` | `MaterialToolbar`, `statusBarColor`, header modal, tombol utama, border input aktif, dan judul halaman |
| `teal_light` | `#E0F2F1` | Latar badge kategori (`badge_teal.xml`) dan `colorPrimaryContainer` |
| `amber_accent` | `#D9822B` | Tombol tambah (`FloatingActionButton`), badge prioritas `URGENT` (`badge_amber.xml`), dan penanda status aktif |
| `amber_soft` | `#FFF8E1` | `colorSecondaryContainer` |
| `bg_soft` | `#F5F7F8` | Latar belakang utama layar agar kartu putih tetap kontras |
| `white` | `#FFFFFFFF` | Latar kartu konten (`MaterialCardView`), bilah navigasi bawah, dan teks di atas warna Teal/Amber |
| `gray_card_done` | `#ECEFF1` | Latar badge netral (`badge_gray.xml`) dan `colorSurfaceVariant` |
| `text_dark` | `#1C2526` | Judul catatan, isi catatan, dan teks utama |
| `text_muted` | `#607D8B` | Subjudul, metadata tanggal/deadline, dan judul item yang sudah selesai |
| `border_gray` | `#CFD8DC` | Garis pemisah (`View`) dan tepi kotak `Spinner` (`spinner_bg.xml`) |
| `red_danger` | `#C62828` | Tombol hapus catatan dan status error (`colorError`) |

---

## 6. Backend Web Service & Skema Database (`database/`)

Seluruh endpoint berada di folder `database/` (disalin ke `htdocs/scoladay/`), menggunakan koneksi inline `MySQLi`, `$c->set_charset("UTF8")`, serta *prepared statement* `bind_param()`:

| File Endpoint | Method | Parameter `POST` | Fungsi |
| :--- | :---: | :--- | :--- |
| `getnotes.php` | `POST` | - | Mengambil seluruh catatan dari tabel `notes` (`ORDER BY is_done ASC, id DESC`) |
| `insertnote.php` | `POST` | `type`, `title`, `note`, `subject`, `category`, `due_date`, `is_marked`, `is_done`, `image_url` | Menambahkan catatan Daily atau tugas Academic baru |
| `editnote.php` | `POST` | Mode `toggle`: `id`, `mode`, `is_done`<br/>Mode `full`: `id`, `mode`, `title`, `note`, `subject`, `category`, `due_date`, `is_marked`, `is_done`, `image_url` | Mengubah status selesai checklist (`toggle`) atau memperbarui seluruh detail catatan (`full`) |
| `deletenote.php` | `POST` | `id` | Menghapus catatan berdasarkan `id` |

### Skema Tabel `notes` (`scoladaydb.sql`)

| Kolom | Tipe Data | Keterangan |
| :--- | :--- | :--- |
| `id` | `INT(10) UNSIGNED AUTO_INCREMENT` | Primary Key catatan |
| `type` | `VARCHAR(20)` | `"DAILY"` atau `"ACADEMIC"` |
| `title` | `VARCHAR(150)` | Judul rencana harian (`Plan Name`) atau nama tugas (`Task Name`) |
| `note` | `TEXT` | Isi catatan tambahan / deskripsi diary |
| `subject` | `VARCHAR(100)` | Mata kuliah (`"-"` untuk Daily; pilihan `Spinner` untuk Academic) |
| `category` | `VARCHAR(30)` | Waktu (`Morning`/`Afternoon`/`Evening`) atau prioritas (`Normal`/`Important`/`Urgent`) |
| `due_date` | `VARCHAR(20)` | Tanggal kegiatan atau *deadline* tugas (`dd MMM yyyy`) |
| `is_marked` | `TINYINT(1)` | Penanda `Routine` (Daily) atau `Tugas Kelompok` (Academic) (`1` / `0`) |
| `is_done` | `TINYINT(1)` | Status selesai (`1` = selesai, `0` = aktif) |
| `image_url` | `VARCHAR(255)` | URL gambar lampiran opsional (dimuat dengan `Picasso`) |

### Format Respon JSON
* **Sukses:** `{"result":"SUCCESS","data":[...]}` (pada `getnotes.php`) atau `{"result":"SUCCESS","message":"..."}` (pada `insertnote.php`, `editnote.php`, `deletenote.php`).
* **Gagal:** `{"result":"ERROR","message":"..."}`.
