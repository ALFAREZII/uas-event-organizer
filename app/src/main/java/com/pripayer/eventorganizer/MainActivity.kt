package com.pripayer.eventorganizer

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.pripayer.eventorganizer.data.RetrofitClient
import com.pripayer.eventorganizer.data.TiketItem
import com.pripayer.eventorganizer.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: TiketAdapter

    private val formLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            binding.etSearch.text.clear()
            loadTiket(keyword = null)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupActions()
        loadTiket(keyword = null)
    }

    private fun setupRecyclerView() {
        adapter = TiketAdapter(
            items = emptyList(),
            onItemClick = { item -> showDetailTiket(item.id) },
            onEditClick = { item -> openEditForm(item) },
            onDeleteClick = { item -> confirmDeleteTiket(item) }
        )
        binding.rvTiket.layoutManager = LinearLayoutManager(this)
        binding.rvTiket.adapter = adapter
    }

    private fun setupActions() {
        binding.btnCari.setOnClickListener {
            val query = binding.etSearch.text.toString().trim()
            loadTiket(keyword = query)
        }

        binding.btnReset.setOnClickListener {
            binding.etSearch.text.clear()
            loadTiket(keyword = null)
        }

        binding.btnTambah.setOnClickListener {
            val intent = Intent(this, FormTiketActivity::class.java)
            formLauncher.launch(intent)
        }
    }

    private fun openEditForm(item: TiketItem) {
        val intent = Intent(this, FormTiketActivity::class.java).apply {
            putExtra(FormTiketActivity.EXTRA_MODE, FormTiketActivity.MODE_EDIT)
            putExtra(FormTiketActivity.EXTRA_ID, item.id)
            putExtra(FormTiketActivity.EXTRA_KATEGORI, item.kategori)
            putExtra(FormTiketActivity.EXTRA_HARGA, item.harga)
            putExtra(FormTiketActivity.EXTRA_KUOTA, item.kuota)
            putExtra(FormTiketActivity.EXTRA_NAMA_EVENT, item.namaEvent ?: "")
        }
        formLauncher.launch(intent)
    }

    private fun confirmDeleteTiket(item: TiketItem) {
        AlertDialog.Builder(this)
            .setTitle("Konfirmasi Hapus")
            .setMessage("Hapus tiket '${item.kategori}' (${item.namaEvent ?: "-"})? Tindakan ini tidak bisa dibatalkan.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                deleteTiket(item.id)
            }
            .show()
    }

    private fun deleteTiket(id: Int) {
        lifecycleScope.launch {
            binding.progressBar.visibility = View.VISIBLE
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.api.deleteTiket(id)
                }

                if (response.isSuccessful && response.body()?.status == true) {
                    Toast.makeText(
                        this@MainActivity,
                        response.body()?.message ?: "Data tiket berhasil dihapus",
                        Toast.LENGTH_SHORT
                    ).show()
                    loadTiket(keyword = binding.etSearch.text.toString().trim().ifEmpty { null })
                } else {
                    val errMsg = RetrofitClient.parseErrorMessage(response.errorBody()?.string())
                    Toast.makeText(
                        this@MainActivity,
                        "Gagal (${response.code()}): $errMsg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    RetrofitClient.formatNetworkException(e),
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun loadTiket(keyword: String?) {
        lifecycleScope.launch {
            binding.progressBar.visibility = View.VISIBLE
            binding.tvEmpty.visibility = View.GONE
            try {
                val response = withContext(Dispatchers.IO) {
                    if (keyword != null) {
                        RetrofitClient.api.searchTiket(keyword)
                    } else {
                        RetrofitClient.api.getTiket()
                    }
                }

                if (response.isSuccessful && response.body()?.status == true) {
                    val data = response.body()?.data.orEmpty()
                    adapter.updateData(data)
                    if (data.isEmpty()) {
                        binding.tvEmpty.visibility = View.VISIBLE
                        binding.rvTiket.visibility = View.GONE
                    } else {
                        binding.tvEmpty.visibility = View.GONE
                        binding.rvTiket.visibility = View.VISIBLE
                    }
                } else {
                    val errMsg = RetrofitClient.parseErrorMessage(response.errorBody()?.string())
                    Toast.makeText(
                        this@MainActivity,
                        "Gagal (${response.code()}): $errMsg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    RetrofitClient.formatNetworkException(e),
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private fun showDetailTiket(id: Int) {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.api.getTiketById(id)
                }

                if (response.isSuccessful && response.body()?.status == true) {
                    val detail: TiketItem? = response.body()?.data
                    if (detail != null) {
                        val pesan = """
                            ID: ${detail.id}
                            Kategori: ${detail.kategori}
                            Event: ${detail.namaEvent ?: "-"}
                            Harga: Rp ${detail.harga}
                            Kuota: ${detail.kuota}
                        """.trimIndent()

                        AlertDialog.Builder(this@MainActivity)
                            .setTitle("Detail Tiket")
                            .setMessage(pesan)
                            .setPositiveButton("Tutup", null)
                            .show()
                    }
                } else {
                    val errMsg = RetrofitClient.parseErrorMessage(response.errorBody()?.string())
                    Toast.makeText(
                        this@MainActivity,
                        "Gagal (${response.code()}): $errMsg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@MainActivity,
                    RetrofitClient.formatNetworkException(e),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
}