package com.bpjs.scoladay

object NoteData {
    val subjects = arrayOf(
        "Mobile Programming",
        "Data Structures",
        "Database",
        "Artificial Intelligence",
        "Statistics",
        "Other"
    )

    val dailyFilters = arrayOf(
        "Semua",
        "Morning",
        "Afternoon",
        "Evening"
    )

    val academicFilters = arrayOf(
        "Semua",
        "Mobile Programming",
        "Data Structures",
        "Database",
        "Artificial Intelligence",
        "Statistics",
        "Other"
    )

    fun getInitialNotes(): ArrayList<Note> {
        return arrayListOf(
            Note(
                1,
                "DAILY",
                "Review materi kuliah",
                "Baca ulang slide Week 9 dan Week 11 sebelum mulai coding proyek UAS.",
                "-",
                "Morning",
                "29 Nov 2026",
                1,
                0,
                ""
            ),
            Note(
                2,
                "DAILY",
                "Olahraga pagi",
                "Olahraga ringan selama 20 menit agar fokus kuliah tetap terjaga.",
                "-",
                "Morning",
                "29 Nov 2026",
                1,
                0,
                ""
            ),
            Note(
                3,
                "DAILY",
                "Beli buku baru",
                "Membeli buku catatan dan referensi Kotlin untuk ringkasan semester 5.",
                "-",
                "Afternoon",
                "29 Nov 2026",
                1,
                1,
                "https://picsum.photos/id/24/300/300"
            ),
            Note(
                4,
                "ACADEMIC",
                "Menyelesaikan Project SIMOBILE",
                "Pastikan semua endpoint PHP dan Volley berjalan lancar.",
                "Mobile Programming",
                "Urgent",
                "04 Dec 2026",
                1,
                0,
                ""
            ),
            Note(
                5,
                "ACADEMIC",
                "Kuis Kecerdasan Buatan",
                "Pelajari materi heuristic search dan decision tree sebelum Quiz besok.",
                "Artificial Intelligence",
                "Important",
                "30 Nov 2026",
                0,
                0,
                ""
            ),
            Note(
                6,
                "ACADEMIC",
                "Binary Tree Assignment",
                "Implementasi traversal preorder, inorder, postorder dan verifikasi test case.",
                "Data Structures",
                "Normal",
                "02 Dec 2026",
                0,
                1,
                ""
            )
        )
    }
}
