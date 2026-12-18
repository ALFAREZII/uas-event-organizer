package com.pripayer.eventorganizer

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.pripayer.eventorganizer.data.RetrofitClient
import com.pripayer.eventorganizer.data.TiketRequest
import com.pripayer.eventorganizer.databinding.ActivityFormTiketBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FormTiketActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFormTiketBinding
    private var mode: String = MODE_ADD
    private var editId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFormTiketBinding.inflate(layoutInflater)
        setContentView(binding.root)

//EDITTTTTTT PART
        //kerja edit part wowwww

        mode = intent.getStringExtra(EXTRA_MODE) ?: MODE_ADD
        if (mode == MODE_EDIT) {
            editId = intent.getIntExtra(EXTRA_ID, 0)
            val kategoriAwal = intent.getStringExtra(EXTRA_KATEGORI).orEmpty()
            val hargaAwal = intent.getIntExtra(EXTRA_HARGA, 0)
            val kuotaAwal = intent.getIntExtra(EXTRA_KUOTA, 0)
            val namaEventAwal = intent.getStringExtra(EXTRA_NAMA_EVENT).orEmpty()

            binding.tvJudulForm.text = "Edit Tiket Event"
            binding.tvInfoId.visibility = View.VISIBLE
            binding.tvInfoId.text = "Mengedit ID Tiket: #$editId | Event saat ini: ${namaEventAwal.ifEmpty { "-" }} (masukkan ID Event angka sesuai tabel master)"

            binding.etKategori.setText(kategoriAwal)
            binding.etHarga.setText(hargaAwal.toString())
            binding.etKuota.setText(kuotaAwal.toString())
        }

        binding.btnBatal.setOnClickListener {
            finish()
        }

        binding.btnSimpan.setOnClickListener {
            submitForm()
        }
    }

    //Tempet nambah tiket event. ID harus sesuai yang di PHPmyadmin
    //[ Database: event_organizer -> Events ]
    private fun submitForm() {
        val eventIdText = binding.etEventId.text.toString().trim()
        val kategori = binding.etKategori.text.toString().trim()
        val hargaText = binding.etHarga.text.toString().trim()
        val kuotaText = binding.etKuota.text.toString().trim()

        // VALIDASI BIAR DAKKK LUPAAAA
        //narok anok anok pokok e
        val eventId = eventIdText.toIntOrNull()
        if (eventIdText.isEmpty() || eventId == null || eventId <= 0) {
            binding.etEventId.error = "ID Event wajib berupa angka lebih dari 0"
            binding.etEventId.requestFocus()
            return
        }

        if (kategori.isEmpty()) {
            binding.etKategori.error = "Kategori tiket wajib diisi bro"
            binding.etKategori.requestFocus()
            return
        }

        val harga = hargaText.toIntOrNull()
        if (hargaText.isEmpty() || harga == null || harga < 0) {
            binding.etHarga.error = "Harga wajib berupa angka valid"
            binding.etHarga.requestFocus()
            return
        }

        val kuota = kuotaText.toIntOrNull()
        if (kuotaText.isEmpty() || kuota == null || kuota <= 0) {
            binding.etKuota.error = "Kuota wajib berupa angka lebih dari 0 yaa"
            binding.etKuota.requestFocus()
            return
        }

        val payload = TiketRequest(
            kategori = kategori,
            harga = harga,
            kuota = kuota,
            eventId = eventId
        )

        lifecycleScope.launch {
            setLoading(true)
            try {
                val response = withContext(Dispatchers.IO) {
                    if (mode == MODE_EDIT) {
                        RetrofitClient.api.updateTiket(editId, payload)
                    } else {
                        RetrofitClient.api.createTiket(payload)
                    }
                }

                    //Pesan  notif misal lah di tambah data tiket e
                if (response.isSuccessful && response.body()?.status == true) {
                    val pesanSukses = if (mode == MODE_EDIT) {
                        response.body()?.message ?: "Data tiket berhasil diubah"
                    } else {
                        response.body()?.message ?: "Data tiket berhasil ditambahkan"
                    }
                    Toast.makeText(this@FormTiketActivity, pesanSukses, Toast.LENGTH_SHORT).show()
                    setResult(RESULT_OK)
                    finish()
                } else {
                    val errMsg = RetrofitClient.parseErrorMessage(response.errorBody()?.string())
                    Toast.makeText(
                        this@FormTiketActivity,
                        "Gagal (${response.code()}): $errMsg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@FormTiketActivity,
                    RetrofitClient.formatNetworkException(e),
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                setLoading(false)
            }
        }
    }

    private fun setLoading(isLoading: Boolean) {
        binding.progressForm.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnSimpan.isEnabled = !isLoading
        binding.btnBatal.isEnabled = !isLoading
    }

    companion object {
        const val EXTRA_MODE = "extra_mode"
        const val EXTRA_ID = "extra_id"
        const val EXTRA_KATEGORI = "extra_kategori"
        const val EXTRA_HARGA = "extra_harga"
        const val EXTRA_KUOTA = "extra_kuota"
        const val EXTRA_NAMA_EVENT = "extra_nama_event"

        const val MODE_ADD = "mode_add"
        const val MODE_EDIT = "mode_edit"
    }
}