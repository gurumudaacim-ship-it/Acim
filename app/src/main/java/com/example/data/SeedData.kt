package com.example.data

import com.example.util.Formatters

object SeedData {

    val initialStudents: List<StudentEntity> = listOf(
        StudentEntity(
            fullName = "Budi Santoso",
            birthDate = "2012-05-14",
            regu = "Elang",
            rank = "Ramu",
            gender = "Putra"
        ),
        StudentEntity(
            fullName = "Siti Rahmawati",
            birthDate = "2012-08-22",
            regu = "Melati",
            rank = "Rakit",
            gender = "Putri"
        ),
        StudentEntity(
            fullName = "Ahmad Fauzi",
            birthDate = "2011-11-03",
            regu = "Garuda",
            rank = "Terap",
            gender = "Putra"
        ),
        StudentEntity(
            fullName = "Nadia Putri Lestari",
            birthDate = "2012-02-19",
            regu = "Anggrek",
            rank = "Ramu",
            gender = "Putri"
        ),
        StudentEntity(
            fullName = "Rizki Pratama",
            birthDate = "2011-09-27",
            regu = "Elang",
            rank = "Rakit",
            gender = "Putra"
        ),
        StudentEntity(
            fullName = "Aulia Azzahra",
            birthDate = "2012-07-11",
            regu = "Melati",
            rank = "Terap",
            gender = "Putri"
        ),
        StudentEntity(
            fullName = "Daffa Maulana",
            birthDate = "2012-12-04",
            regu = "Rajawali",
            rank = "Ramu",
            gender = "Putra"
        ),
        StudentEntity(
            fullName = "Intan Permata Sari",
            birthDate = "2011-04-30",
            regu = "Kenanga",
            rank = "Rakit",
            gender = "Putri"
        )
    )

    fun buildInitialAttendances(students: List<StudentEntity>): List<AttendanceEntity> {
        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        val dToday = Formatters.todayIso()
        val d1 = Formatters.daysAgoIso(7)
        val d2 = Formatters.daysAgoIso(14)
        val d3 = Formatters.daysAgoIso(21)

        val records = mutableListOf<AttendanceEntity>()
        students.forEachIndexed { idx, s ->
            // 3 weeks ago
            records += AttendanceEntity(
                studentId = s.id,
                studentName = s.fullName,
                studentRegu = s.regu,
                studentGender = s.gender,
                date = d3,
                status = if (idx == 6) AttendanceStatus.IZIN else AttendanceStatus.HADIR,
                timestamp = now - (21 * 24 * hour) + (idx * 60_000L),
                note = if (idx == 6) "Acara keluarga" else "Tepat waktu",
                syncStatus = SyncStatus.SYNCED,
                verifiedByAdmin = true
            )
            // 2 weeks ago
            records += AttendanceEntity(
                studentId = s.id,
                studentName = s.fullName,
                studentRegu = s.regu,
                studentGender = s.gender,
                date = d2,
                status = when (idx) {
                    3 -> AttendanceStatus.SAKIT
                    else -> AttendanceStatus.HADIR
                },
                timestamp = now - (14 * 24 * hour) + (idx * 60_000L),
                note = if (idx == 3) "Demam ringan" else "Latihan lengkap",
                syncStatus = SyncStatus.SYNCED,
                verifiedByAdmin = true
            )
            // Last week
            records += AttendanceEntity(
                studentId = s.id,
                studentName = s.fullName,
                studentRegu = s.regu,
                studentGender = s.gender,
                date = d1,
                status = when (idx) {
                    4 -> AttendanceStatus.IZIN
                    7 -> AttendanceStatus.SAKIT
                    else -> AttendanceStatus.HADIR
                },
                timestamp = now - (7 * 24 * hour) + (idx * 60_000L),
                note = when (idx) {
                    4 -> "Lomba sekolah"
                    7 -> "Surat orang tua"
                    else -> "Mengikuti apel pembukaan"
                },
                syncStatus = SyncStatus.SYNCED,
                verifiedByAdmin = true
            )
            // Today (leave Budi Santoso un-checked so user can immediately test 1-click self check-in!)
            if (s.fullName != "Budi Santoso" && idx in listOf(1, 2, 3, 5)) {
                records += AttendanceEntity(
                    studentId = s.id,
                    studentName = s.fullName,
                    studentRegu = s.regu,
                    studentGender = s.gender,
                    date = dToday,
                    status = AttendanceStatus.HADIR,
                    timestamp = now - (idx * 8 * 60_000L),
                    note = "Check-in mandiri",
                    syncStatus = SyncStatus.SYNCED,
                    verifiedByAdmin = idx == 2
                )
            }
        }
        return records
    }

    fun initialMaterials(): List<MaterialEntity> {
        val now = System.currentTimeMillis()
        val day = 86_400_000L
        return listOf(
            MaterialEntity(
                title = "Dasar Peraturan Baris-Berbaris (PBB)",
                category = "PBB",
                type = "Foto",
                summary = "Sikap sempurna, istirahat di tempat, hadap kanan/kiri, serta langkah tegap Penggalang.",
                content = """
                    1. Sikap Sempurna ("Siap, Gerak!"):
                       • Tumit dirapatkan, ujung kaki dibuka membentuk sudut ±45°.
                       • Lutut lurus dan paha dirapatkan, badan tegak dengan dada dibusungkan.
                       • Kedua tangan mengepal santai lurus di samping paha.
                       • Pandangan lurus ke depan dan dagu ditarik sedikit.

                    2. Aba-aba Dasar:
                       • Peringatan: "Kepada Pembina Upacara..."
                       • Pelaksanaan: "Hormat, Gerak!" / "Hadap kanan, Gerak!"

                    3. Latihan Penggalang Gudep 26.110–26.112:
                       Lakukan formasi berbanjar 10 orang per regu sebelum upacara pembukaan.
                """.trimIndent(),
                resourceUri = "drawable:img_materi_pbb",
                fileName = "Poster_PBB_Penggalang.jpg",
                createdAt = now - (5 * day),
                isCompleted = true
            ),
            MaterialEntity(
                title = "Simpul & Ikatan Tali-Temali",
                category = "Tali-Temali",
                type = "Dokumen",
                summary = "Panduan praktis simpul mati, simpul pangkal, simpul jangkar, dan ikatan palang untuk pioneering.",
                content = """
                    Simpul Wajib Penggalang Ramu & Rakit:
                    • Simpul Mati: menyambung dua utas tali yang sama besar dan tidak licin.
                    • Simpul Pangkal: memulai dan mengakhiri ikatan pada tongkat/bambu.
                    • Simpul Jangkar: menambatkan tali pada tiang atau membuat tandu darurat.
                    • Simpul Tiang: membuat mata tali yang tidak mudah mengencang (evakuasi).

                    Ikatan Pioneering:
                    • Ikatan Palang: menyatukan dua tongkat yang bersilangan tegak lurus (90°).
                    • Ikatan Silang: menyatukan dua tongkat bersilangan miring (bentuk X).

                    Tips: Gunakan tali pramuka kering berbahan katun 5–10 meter agar simpul tidak licin.
                """.trimIndent(),
                resourceUri = "drawable:img_materi_talitemali",
                fileName = "Modul_Tali_Temali_SMPI.pdf",
                createdAt = now - (3 * day),
                isCompleted = false
            ),
            MaterialEntity(
                title = "Sandi Morse, Kotak & Semaphore",
                category = "Sandi",
                type = "Video",
                summary = "Teknik menghafal cepat Morse (titik-garis) dengan peluit serta posisi bendera Semaphore.",
                content = """
                    Huruf Vokal & Dasar Sandi Morse:
                    A = .-    B = -...  C = -.-.  D = -..   E = .
                    I = ..    M = --    N = -.    O = ---   S = ...
                    T = -     U = ..-

                    Tips Semaphore:
                    • Bendera dipegang dengan jari telunjuk memanjang lurus pada gagang.
                    • Bagi posisi tubuh menjadi 8 arah jarum jam agar sudut tangan presisi.
                    • Selalu kembali ke posisi "Istirahat" (silang di bawah) saat jeda antar kata.

                    Tautan Video: Gunakan tombol Putar Video untuk menonton peragaan semaphore.
                """.trimIndent(),
                resourceUri = "https://www.youtube.com/results?search_query=materi+sandi+morse+semaphore+pramuka+penggalang",
                fileName = "Tutorial_Morse_Semaphore.mp4",
                createdAt = now - (2 * day),
                isCompleted = false
            ),
            MaterialEntity(
                title = "Daftar Uji SKU & SKK Penggalang",
                category = "SKU/SKK",
                type = "Teks",
                summary = "Ringkasan poin pencapaian Syarat Kecakapan Umum (Ramu, Rakit, Terap) semester ini.",
                content = """
                    Fokus Uji SKU Bulan Ini — SMPI Atsanawiyah Cikadu:
                    1. Mengetahui dan mengamalkan Tri Satya serta Dasa Darma Pramuka.
                    2. Memahami sejarah singkat Kepanduan dan kepramukaan di Indonesia.
                    3. Mampu menjelaskan arah mata angin dengan kompas bidik.
                    4. Dapat membuat minimal 4 simpul dasar dan mengaplikasikannya pada pionering.
                    5. Menunjukkan kedisiplinan hadir latihan rutin minimal 80% per bulan.

                    Pengujian dilaksanakan setiap Sabtu pukul 15.30 WIB bersama Kakak Pembina.
                """.trimIndent(),
                resourceUri = "drawable:img_materi_sandi",
                fileName = "Checklist_SKU_Penggalang.docx",
                createdAt = now - day,
                isCompleted = true
            ),
            MaterialEntity(
                title = "Isyarat Bendera Semaphore Dasar",
                category = "Semaphore",
                type = "Foto",
                summary = "Lingkaran posisi huruf A–Z menggunakan dua bendera merah-kuning standar Kwarcab.",
                content = """
                    Lingkaran 1 (Tangan Kanan tetap/putar): A, B, C, D, E, F, G.
                    Lingkaran 2: H, I, K, L, M, N.
                    Lingkaran 3: O, P, Q, R, S.
                    Lingkaran 4: T, U, Y, dan tanda salah/ulangi.

                    Latihan Regu: Kirimkan nama regumu secara bergantian dengan jarak 15 meter.
                """.trimIndent(),
                resourceUri = "drawable:img_materi_sandi",
                fileName = "Kartu_Semaphore_Lengkap.png",
                createdAt = now - (4 * day),
                isCompleted = false
            )
        )
    }

    fun initialActivities(): List<ActivityEntity> {
        return listOf(
            ActivityEntity(
                title = "Latihan Rutin Mingguan: PBB & Sandi",
                date = Formatters.todayIso(),
                time = "14.30 – 16.30 WIB",
                location = "Lapangan SMPI Atsanawiyah Cikadu",
                category = "Latihan Mingguan",
                description = "Apel pembukaan, materi PBB tongkat, latihan berpasangan sandi Morse peluit, dan evaluasi regu.",
                isDone = false
            ),
            ActivityEntity(
                title = "Persiapan Pionering & Tali-Temali",
                date = Formatters.daysAheadIso(7),
                time = "14.00 – 16.30 WIB",
                location = "Halaman Utama Gudep 26.110–26.112",
                category = "Latihan Mingguan",
                description = "Pembuatan gapura mini dan rak sepatu dari bambu untuk persiapan perkemahan semester.",
                isDone = false
            ),
            ActivityEntity(
                title = "Perkemahan Jumat–Sabtu (Perjusa) & Pelantikan Ramu",
                date = Formatters.daysAheadIso(14),
                time = "13.00 WIB – Selesai",
                location = "Bumi Perkemahan Cikadu Cianjur",
                category = "Perkemahan",
                description = "Pelantikan Penggalang Ramu, api unggun, pentas seni regu, dan penjelajahan alam sekitar.",
                isDone = false
            ),
            ActivityEntity(
                title = "Gladi Upacara Hari Pramuka",
                date = Formatters.daysAgoIso(7),
                time = "14.30 – 16.00 WIB",
                location = "Lapangan Utama Sekolah",
                category = "Pelantikan",
                description = "Latihan petugas upacara dan pengibaran bendera oleh regu Garuda & Melati.",
                isDone = true
            ),
            ActivityEntity(
                title = "Seleksi Lomba Semapore Kwarran Cikadu",
                date = Formatters.daysAgoIso(14),
                time = "08.00 – 12.00 WIB",
                location = "Aula SMPI Atsanawiyah",
                category = "Lomba",
                description = "Uji kecepatan kirim & terima pesan semaphore antar regu Penggalang.",
                isDone = true
            )
        )
    }

    fun initialDocumentations(students: List<StudentEntity>): List<DocumentationEntity> {
        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        val s1 = students.getOrNull(1)
        val s2 = students.getOrNull(2)
        val s3 = students.getOrNull(0)
        return listOf(
            DocumentationEntity(
                studentId = s2?.id ?: 3L,
                studentName = s2?.fullName ?: "Ahmad Fauzi",
                studentRegu = s2?.regu ?: "Garuda",
                activityTitle = "Latihan Rutin Mingguan: PBB & Sandi",
                mediaType = "Foto",
                fileName = "PBB_Regu_Garuda.jpg",
                fileSizeBytes = 2_450_000L,
                localUri = "drawable:img_materi_pbb",
                caption = "Barisan langkah tegap Regu Garuda saat gladi upacara minggu lalu.",
                timestamp = now - (5 * hour),
                approvalStatus = ApprovalStatus.APPROVED,
                syncStatus = SyncStatus.SYNCED
            ),
            DocumentationEntity(
                studentId = s1?.id ?: 2L,
                studentName = s1?.fullName ?: "Siti Rahmawati",
                studentRegu = s1?.regu ?: "Melati",
                activityTitle = "Persiapan Pionering & Tali-Temali",
                mediaType = "Foto",
                fileName = "Simpul_Palang_Melati.jpg",
                fileSizeBytes = 3_120_000L,
                localUri = "drawable:img_materi_talitemali",
                caption = "Hasil latihan ikatan palang dan simpul pangkal Regu Melati.",
                timestamp = now - (2 * hour),
                approvalStatus = ApprovalStatus.PENDING,
                syncStatus = SyncStatus.SYNCED
            ),
            DocumentationEntity(
                studentId = s3?.id ?: 1L,
                studentName = s3?.fullName ?: "Budi Santoso",
                studentRegu = s3?.regu ?: "Elang",
                activityTitle = "Perkemahan Jumat–Sabtu (Perjusa) & Pelantikan Ramu",
                mediaType = "Video",
                fileName = "Persiapan_Tenda_Elang.mp4",
                fileSizeBytes = 18_750_000L,
                localUri = "drawable:img_pangkalan_hero",
                caption = "Simulasi pendirian tenda dan tata letak perkemahan Regu Elang.",
                timestamp = now - (45 * 60_000L),
                approvalStatus = ApprovalStatus.PENDING,
                syncStatus = SyncStatus.SYNCED
            )
        )
    }

    fun initialLogs(): List<ActivityLogEntity> {
        val now = System.currentTimeMillis()
        val min = 60_000L
        return listOf(
            ActivityLogEntity(
                actorName = "Budi Santoso",
                actorRole = "Siswa",
                action = "Unggah Dokumentasi",
                detail = "Video Persiapan_Tenda_Elang.mp4 (17.9 MB) menunggu tinjauan pembina.",
                timestamp = now - (45 * min),
                syncStatus = SyncStatus.SYNCED
            ),
            ActivityLogEntity(
                actorName = "Siti Rahmawati",
                actorRole = "Siswa",
                action = "Unggah Dokumentasi",
                detail = "Foto Simpul_Palang_Melati.jpg dikirim dari Regu Melati.",
                timestamp = now - (120 * min),
                syncStatus = SyncStatus.SYNCED
            ),
            ActivityLogEntity(
                actorName = "Kak Pembina",
                actorRole = "Admin",
                action = "Verifikasi Presensi",
                detail = "Kehadiran Ahmad Fauzi (Garuda) telah diverifikasi.",
                timestamp = now - (180 * min),
                syncStatus = SyncStatus.SYNCED
            ),
            ActivityLogEntity(
                actorName = "Ahmad Fauzi",
                actorRole = "Siswa",
                action = "Unggah Dokumentasi",
                detail = "Foto PBB_Regu_Garuda.jpg disetujui masuk galeri pangkalan.",
                timestamp = now - (300 * min),
                syncStatus = SyncStatus.SYNCED
            )
        )
    }
}
