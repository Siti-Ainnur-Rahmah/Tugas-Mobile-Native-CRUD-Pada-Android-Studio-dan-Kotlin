package com.example.crudmahasiswasqlite

data class Mahasiswa(
    val id: Int = 0,
    val nama: String,
    val nim: String,
    val prodi: String,
    val email: String
)