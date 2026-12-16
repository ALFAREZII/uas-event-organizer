# EventOrganizer — Aplikasi Manajemen Tiket Event (UAS)

Aplikasi client-server manajemen tiket event berbasis **Android (Kotlin)** yang terhubung ke **REST API PHP & MySQL** (`event_organizer`). Project ini dikembangkan sebagai tugas akhir (UAS) dengan mengintegrasikan backend REST API yang telah disusun sebelumnya.

---

## Anggota Kelompok

| Peran Presentasi | NIM | Nama | Fokus Penjelasan |
| :--- | :--- | :--- | :--- |
| Anggota 1 | `2511500089` | FARHEL ARIFQI | Tema, ERD, `schema.sql`, endpoint utama, `BASE_URL`, & demo koneksi |
| Anggota 2 | `2511500059` | Dzaki fauzan | `GET` list / search / detail, `Adapter`, & `RecyclerView` |
| Anggota 3 | `2511500042` | Wabi hamdika | `POST` form, validasi input, & demo status `201` / `409` / `404` |
| Anggota 4 | `2511500046` | Muhammad Alfarezi | `PUT` / `DELETE`, refresh data, `README.md` / `screenshots/`, & kesimpulan |

---

## Tech Stack & Arsitektur

* **Android Client**: Kotlin, Retrofit, Gson, Kotlin Coroutines (`Dispatchers.IO`), ViewBinding, `RecyclerView`, dan OkHttp Logging Interceptor.
* **Backend REST API**: PHP & MySQL (database `event_organizer`, endpoint utama `api/tiket.php` dengan format respons JSON standar `{status, message, data}`).
* **Version Control**: Git & GitHub.

---

## Cara Membuka Aplikasi

1. **Membuka Langsung dari Emulator / Perangkat Uji**:
   * Pastikan emulator Android atau perangkat uji sudah menyala dan server lokal (Apache & MySQL) aktif.
   * Buka **App Drawer** (laci aplikasi) dengan menggeser layar ke atas pada home screen emulator/perangkat.
   * Cari ikon aplikasi **EventOrganizer** (atau nama aplikasi yang terpasang pada paket `com.pripayer.eventorganizer`) lalu ketuk ikonnya untuk membuka aplikasi.

2. **Membuka & Menjalankan Ulang dari Android Studio**:
   * Buka project di **Android Studio** dan tunggu proses **Gradle Sync** selesai.
   * Pilih target perangkat (**Android Emulator** atau perangkat yang terhubung) pada bilah atas Android Studio.
   * Klik tombol **Run** (`▶`) atau tekan `Shift + F10` untuk meng-compile dan membuka aplikasi secara otomatis.
  
---

## Struktur Database (`event_organizer`)

Database `event_organizer` memiliki tabel `events`, `peserta`, dan `tiket`. Berikut struktur kolom tabel `tiket`:

| # | Kolom | Tipe Data | Null | Keterangan / Extra |
| :--- | :--- | :--- | :--- | :--- |
| 1 | `id` | `int(11)` | No | Primary Key, `AUTO_INCREMENT` |
| 2 | `event_id` | `int(11)` | No | Index / relasi ke tabel `events` |
| 3 | `kategori` | `varchar(50)` | No | Nama/kategori tiket (`latin1_swedish_ci`) |
| 4 | `harga` | `int(11)` | No | Harga tiket |
| 5 | `kuota` | `int(11)` | No | Jumlah kuota tiket |

---

## Fitur Utama & Penanganan Status HTTP

* **`GET` (List, Search, & Detail)**: Menampilkan daftar tiket pada `RecyclerView` via `TiketAdapter`, mendukung pencarian (`?search=`) dan reset, menampilkan *empty state* saat data kosong, serta menampilkan dialog detail tiket berdasarkan `id` (`?id=`).
* **`POST` (Tambah Tiket)**: Form input `event_id`, `kategori`, `harga`, dan `kuota` di `FormTiketActivity` dengan validasi sisi client sebelum dikirim ke server. Mengembalikan status `201` saat berhasil dan otomatis me-refresh daftar (`RESULT_OK`).
* **`PUT` (Edit Tiket)**: Mengisi nilai awal tiket pada form edit, mengirim pembaruan ke `tiket.php?id=...`, dan memperbarui daftar saat respons `200` diterima.
* **`DELETE` (Hapus Tiket)**: Menampilkan dialog konfirmasi sebelum menghapus tiket melalui `tiket.php?id=...` dan menyegarkan daftar setelah berhasil (`200`).
* **Error Handling (`400`, `404`, `409`)**: Membaca pesan error dari `errorBody` server (seperti `event_id` tidak ditemukan `404`, duplikasi kategori pada event yang sama `409`, atau validasi/bad request `400`) dan menampilkannya lewat `Toast` tanpa menutup form saat gagal.

---

## Konfigurasi `BASE_URL`

Sesuaikan nilai `BASE_URL` di `RetrofitClient.kt` dengan lingkungan pengujian yang digunakan:

* **Android Emulator**:
  ```kotlin
  const val BASE_URL = "[http://10.0.2.2/UTS_event_organizer/api/](http://10.0.2.2/UTS_event_organizer/api/)"
