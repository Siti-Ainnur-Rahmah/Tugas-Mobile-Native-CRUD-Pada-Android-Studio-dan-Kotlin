package com.example.crudmahasiswasqlite

import android.app.AlertDialog
import android.os.Bundle
import android.widget.*
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity() {
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var listViewMahasiswa: ListView
    private lateinit var adapter: ArrayAdapter<String>
    private val dataTampil = mutableListOf<String>()
    private val objekMahasiswaTampil = mutableListOf<Mahasiswa>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)

        val edtId = findViewById<EditText>(R.id.edtId)
        val edtNama = findViewById<EditText>(R.id.edtNama)
        val edtNim = findViewById<EditText>(R.id.edtNim)
        val edtProdi = findViewById<EditText>(R.id.edtProdi)
        val edtEmail = findViewById<EditText>(R.id.edtEmail)
        val edtSearch = findViewById<EditText>(R.id.edtSearch)

        val btnSimpan = findViewById<Button>(R.id.btnSimpan)
        val btnTampil = findViewById<Button>(R.id.btnTampil)
        val btnUpdate = findViewById<Button>(R.id.btnUpdate)
        val btnHapus = findViewById<Button>(R.id.btnHapus)
        val btnReset = findViewById<Button>(R.id.btnReset)
        val btnCari = findViewById<Button>(R.id.btnCari)

        listViewMahasiswa = findViewById(R.id.listViewMahasiswa)
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, dataTampil)
        listViewMahasiswa.adapter = adapter

        // Menampilkan data awal saat aplikasi baru dibuka
        tampilkanData()

        btnSimpan.setOnClickListener {
            val nama = edtNama.text.toString().trim()
            val nim = edtNim.text.toString().trim()
            val prodi = edtProdi.text.toString().trim()
            val email = edtEmail.text.toString().trim()

            if (nama.isEmpty() || nim.isEmpty() || prodi.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "Semua field harus diisi", Toast.LENGTH_SHORT).show()
            } else {
                // Validasi NIM Unik sebelum simpan
                if (dbHelper.isNimExists(nim)) {
                    Toast.makeText(this, "NIM sudah terdaftar! Gunakan NIM lain.", Toast.LENGTH_SHORT).show()
                } else {
                    val hasil = dbHelper.insertMahasiswa(Mahasiswa(nama = nama, nim = nim, prodi = prodi, email = email))
                    if (hasil > 0) {
                        Toast.makeText(this, "Data berhasil disimpan", Toast.LENGTH_SHORT).show()
                        tampilkanData()
                        resetForm(edtId, edtNama, edtNim, edtProdi, edtEmail)
                    } else {
                        Toast.makeText(this, "Gagal menyimpan data", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        btnTampil.setOnClickListener { tampilkanData() }

        btnUpdate.setOnClickListener {
            val idText = edtId.text.toString().trim()
            val nama = edtNama.text.toString().trim()
            val nim = edtNim.text.toString().trim()
            val prodi = edtProdi.text.toString().trim()
            val email = edtEmail.text.toString().trim()

            if (idText.isEmpty() || nama.isEmpty() || nim.isEmpty() || prodi.isEmpty() || email.isEmpty()) {
                Toast.makeText(this, "ID dan seluruh field harus diisi untuk update", Toast.LENGTH_SHORT).show()
            } else {
                val id = idText.toIntOrNull() ?: 0
                // Validasi NIM Unik sebelum update (kecuali untuk ID yang sedang diedit)
                if (dbHelper.isNimExists(nim, id)) {
                    Toast.makeText(this, "NIM sudah digunakan oleh mahasiswa lain!", Toast.LENGTH_SHORT).show()
                } else {
                    val hasil = dbHelper.updateMahasiswa(
                        Mahasiswa(id = id, nama = nama, nim = nim, prodi = prodi, email = email)
                    )
                    if (hasil > 0) {
                        Toast.makeText(this, "Data berhasil diperbarui", Toast.LENGTH_SHORT).show()
                        tampilkanData()
                        resetForm(edtId, edtNama, edtNim, edtProdi, edtEmail)
                    } else {
                        Toast.makeText(this, "Data tidak ditemukan", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        btnHapus.setOnClickListener {
            val idText = edtId.text.toString().trim()
            if (idText.isEmpty()) {
                Toast.makeText(this, "Masukkan ID yang akan dihapus", Toast.LENGTH_SHORT).show()
            } else {
                // Dialog Konfirmasi Hapus Data
                AlertDialog.Builder(this)
                    .setTitle("Konfirmasi Hapus")
                    .setMessage("Apakah Anda yakin ingin menghapus data dengan ID $idText?")
                    .setPositiveButton("Ya") { _, _ ->
                        val hasil = dbHelper.deleteMahasiswa(idText.toInt())
                        if (hasil > 0) {
                            Toast.makeText(this, "Data berhasil dihapus", Toast.LENGTH_SHORT).show()
                            tampilkanData()
                            resetForm(edtId, edtNama, edtNim, edtProdi, edtEmail)
                        } else {
                            Toast.makeText(this, "Data tidak ditemukan", Toast.LENGTH_SHORT).show()
                        }
                    }
                    .setNegativeButton("Tidak", null)
                    .show()
            }
        }

        // Fitur Reset Form dengan Dialog Konfirmasi
        btnReset.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Konfirmasi Reset")
                .setMessage("Apakah Anda yakin ingin menghapus data formulir ini?")
                .setPositiveButton("Ya") { _, _ ->
                    resetForm(edtId, edtNama, edtNim, edtProdi, edtEmail)
                    edtSearch.text.clear()
                    tampilkanData()
                    Toast.makeText(this, "Formulir telah direset", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Tidak", null)
                .show()
        }

        // FITUR CARI: Tombol Cari
        btnCari.setOnClickListener {
            val keyword = edtSearch.text.toString().trim()
            if (keyword.isEmpty()) {
                tampilkanData()
                Toast.makeText(this, "Masukkan kata kunci pencarian", Toast.LENGTH_SHORT).show()
            } else {
                val hasilCari = dbHelper.searchMahasiswa(keyword)
                updateListView(hasilCari)
                
                if (hasilCari.isEmpty()) {
                    Toast.makeText(this, "Data tidak ditemukan", Toast.LENGTH_SHORT).show()
                } else if (hasilCari.size == 1) {
                    val mhs = hasilCari[0]
                    Toast.makeText(this, "1 data berhasil ketemu atas nama ${mhs.nama} nim ${mhs.nim}", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "${hasilCari.size} data berhasil ditemukan", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // FITUR CARI REAL-TIME: Langsung muncul saat mengetik
        edtSearch.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val keyword = s.toString().trim()
                val hasilCari = dbHelper.searchMahasiswa(keyword)
                updateListView(hasilCari)
            }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })

        listViewMahasiswa.setOnItemClickListener { _, _, position, _ ->
            if (position < objekMahasiswaTampil.size) {
                val dipilih = objekMahasiswaTampil[position]
                edtId.setText(dipilih.id.toString())
                edtNama.setText(dipilih.nama)
                edtNim.setText(dipilih.nim)
                edtProdi.setText(dipilih.prodi)
                edtEmail.setText(dipilih.email)
            }
        }
    }

    private fun tampilkanData() {
        updateListView(dbHelper.getAllMahasiswa())
    }

    private fun updateListView(list: List<Mahasiswa>) {
        dataTampil.clear()
        objekMahasiswaTampil.clear()
        list.forEach {
            objekMahasiswaTampil.add(it)
            dataTampil.add("${it.id} | ${it.nama} | ${it.nim} | ${it.prodi} | ${it.email}")
        }
        adapter.notifyDataSetChanged()
    }

    private fun resetForm(
        edtId: EditText, edtNama: EditText, edtNim: EditText, edtProdi: EditText, edtEmail: EditText
    ) {
        edtId.text.clear()
        edtNama.text.clear()
        edtNim.text.clear()
        edtProdi.text.clear()
        edtEmail.text.clear()
    }
}
