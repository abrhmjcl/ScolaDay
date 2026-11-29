package com.bpjs.scoladay

import android.content.Intent
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.os.BundleCompat
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.bpjs.scoladay.databinding.ActivityNoteDetailBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

class NoteDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityNoteDetailBinding
    private lateinit var currentNote: Note

    companion object {
        const val EXTRA_NOTE = "note"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNoteDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarDetail)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbarDetail.navigationIcon?.setTint(getColor(R.color.white))

        val received = intent.extras?.let {
            BundleCompat.getParcelable(it, EXTRA_NOTE, Note::class.java)
        }
        if (received == null) {
            Toast.makeText(this, "Data catatan tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        currentNote = received

        bindNoteDetails()

        binding.btnDetailToggle.setOnClickListener { toggleStatus() }

        binding.btnDetailEdit.setOnClickListener {
            val dialog = AddNoteFragment.newInstance(currentNote.type, currentNote)
            dialog.show(supportFragmentManager, "editNote")
        }

        binding.btnDetailShare.setOnClickListener {
            val statusLabel = if (currentNote.is_done == 1) "Selesai" else "Aktif"
            val detailBody = if (currentNote.type == "ACADEMIC") {
                "Tugas ScolaDay: ${currentNote.title}\nMata Kuliah: ${currentNote.subject}\nPrioritas: ${currentNote.category}\nDeadline: ${currentNote.due_date}\nStatus: $statusLabel\nCatatan: ${currentNote.note}"
            } else {
                "Daily Plan ScolaDay: ${currentNote.title}\nWaktu: ${currentNote.category}\nTanggal: ${currentNote.due_date}\nStatus: $statusLabel\nDiary: ${currentNote.note}"
            }
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, detailBody)
                type = "text/plain"
            }
            startActivity(Intent.createChooser(sendIntent, "Bagikan Catatan"))
        }

        binding.btnDetailDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(getString(R.string.dialog_delete_title))
                .setMessage(getString(R.string.dialog_delete_message))
                .setPositiveButton("Hapus") { dialog, _ ->
                    dialog.dismiss()
                    deleteNote()
                }
                .setNegativeButton("Batal") { dialog, _ ->
                    dialog.dismiss()
                }
                .create()
                .show()
        }
    }

    private fun bindNoteDetails() {
        val isDone = currentNote.is_done == 1
        binding.txtDetailTypeBadge.text = if (currentNote.type == "ACADEMIC") "ACADEMIC TASK" else "DAILY PLAN"
        binding.txtDetailTitle.text = currentNote.title
        binding.txtDetailNote.text = if (currentNote.note.isEmpty()) {
            "Belum ada catatan detail."
        } else {
            currentNote.note
        }

        if (currentNote.type == "ACADEMIC") {
            val groupLabel = if (currentNote.is_marked == 1) "Tugas Kelompok" else "Individu"
            binding.txtDetailMeta.text = "${currentNote.subject} • ${currentNote.category} • Due ${currentNote.due_date} • $groupLabel"
        } else {
            val routineLabel = if (currentNote.is_marked == 1) "Routine" else "Harian"
            binding.txtDetailMeta.text = "${currentNote.category} • ${currentNote.due_date} • $routineLabel"
        }

        binding.txtDetailStatus.text = if (isDone) "Status: Selesai" else "Status: Aktif"
        binding.btnDetailToggle.text = if (isDone) "Batal Selesai" else "Tandai Selesai"

        if (currentNote.image_url.isNotEmpty()) {
            binding.imgDetailBanner.visibility = View.VISIBLE
            binding.imgDetailBanner.setImageResource(R.drawable.baseline_image_24)
            val builder = Picasso.Builder(this)
            builder.listener { _, _, exception -> exception.printStackTrace() }
            builder.build().load(currentNote.image_url).into(binding.imgDetailBanner)

            if (isDone) {
                val colorMatrix = ColorMatrix().apply { setSaturation(0f) }
                val colorFilter = ColorMatrixColorFilter(colorMatrix)
                binding.imgDetailBanner.colorFilter = colorFilter
            } else {
                binding.imgDetailBanner.clearColorFilter()
            }
        } else {
            binding.imgDetailBanner.clearColorFilter()
            binding.imgDetailBanner.visibility = View.GONE
        }
    }

    private fun toggleStatus() {
        val newStatus = if (currentNote.is_done == 1) 0 else 1
        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/scoladay/editnote.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST,
            url,
            { response ->
                Log.d("cekparams", response)
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS") {
                        currentNote.is_done = newStatus
                        bindNoteDetails()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Gagal memproses status", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Log.e("cekparams", error.message.toString())
                Toast.makeText(this, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = currentNote.id.toString()
                params["mode"] = "toggle"
                params["is_done"] = newStatus.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun deleteNote() {
        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/scoladay/deletenote.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST,
            url,
            { response ->
                Log.d("cekparams", response)
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS") {
                        Toast.makeText(this, "Catatan berhasil dihapus", Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        Toast.makeText(this, obj.optString("message", "Gagal menghapus"), Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Gagal memproses respon server", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Log.e("cekparams", error.message.toString())
                Toast.makeText(this, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = currentNote.id.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> finish()
        }
        return true
    }
}
