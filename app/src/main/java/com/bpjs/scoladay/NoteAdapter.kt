package com.bpjs.scoladay

import android.content.Intent
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.bpjs.scoladay.databinding.NoteCardBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject

class NoteAdapter(val notes: ArrayList<Note>) :
    RecyclerView.Adapter<NoteAdapter.NoteViewHolder>() {

    class NoteViewHolder(val binding: NoteCardBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NoteViewHolder {
        val binding = NoteCardBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return NoteViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NoteViewHolder, position: Int) {
        val item = notes[position]
        val context = holder.itemView.context
        val isDone = item.is_done == 1
        val isUrgent = item.type == "ACADEMIC" && item.category == "Urgent"

        with(holder.binding) {
            cbNoteDone.setOnCheckedChangeListener(null)
            cbNoteDone.isChecked = isDone
            txtNoteTitle.text = item.title

            if (item.type == "DAILY") {
                val preview = if (item.note.isNotEmpty()) item.note else item.due_date
                txtNoteSubtitle.text = preview
                txtBadgePrimary.text = if (item.is_marked == 1) "Routine" else "Daily Plan"
                txtBadgeNormal.text = item.category
                txtBadgeNormal.visibility = View.VISIBLE
                txtBadgeUrgent.visibility = View.GONE
            } else {
                val deadlineInfo = if (item.due_date.isNotEmpty()) "Due ${item.due_date}" else "Tanpa deadline"
                val groupTag = if (item.is_marked == 1) " • Group" else ""
                txtNoteSubtitle.text = "${item.subject} • $deadlineInfo$groupTag"
                txtBadgePrimary.text = item.subject

                if (isUrgent && !isDone) {
                    txtBadgeNormal.visibility = View.GONE
                    txtBadgeUrgent.text = item.category.uppercase()
                    txtBadgeUrgent.visibility = View.VISIBLE
                } else {
                    txtBadgeUrgent.visibility = View.GONE
                    txtBadgeNormal.text = item.category.uppercase()
                    txtBadgeNormal.visibility = View.VISIBLE
                }
            }

            if (isDone) {
                txtNoteTitle.setTextColor(Color.parseColor("#607D8B"))
            } else if (isUrgent) {
                txtNoteTitle.setTextColor(Color.parseColor("#D9822B"))
            } else {
                txtNoteTitle.setTextColor(Color.parseColor("#1C2526"))
            }

            if (item.image_url.isNotEmpty()) {
                imgNoteThumb.visibility = View.VISIBLE
                imgNoteThumb.setImageResource(R.drawable.baseline_image_24)
                val builder = Picasso.Builder(context)
                builder.listener { _, _, exception -> exception.printStackTrace() }
                builder.build().load(item.image_url).into(imgNoteThumb)

                if (isDone) {
                    val colorMatrix = ColorMatrix().apply {
                        setSaturation(0f)
                    }
                    val colorFilter = ColorMatrixColorFilter(colorMatrix)
                    imgNoteThumb.colorFilter = colorFilter
                } else {
                    imgNoteThumb.clearColorFilter()
                }
            } else {
                imgNoteThumb.clearColorFilter()
                imgNoteThumb.visibility = View.GONE
            }

            cbNoteDone.setOnClickListener {
                val currentPos = holder.bindingAdapterPosition
                if (currentPos == RecyclerView.NO_POSITION) return@setOnClickListener

                val target = notes[currentPos]
                val newStatus = if (target.is_done == 1) 0 else 1
                val q = Volley.newRequestQueue(context)
                val url = "http://10.0.2.2/scoladay/editnote.php"

                val stringRequest = object : StringRequest(
                    Request.Method.POST,
                    url,
                    { response ->
                        Log.d("cekparams", response)
                        try {
                            val obj = JSONObject(response)
                            if (obj.getString("result") == "SUCCESS") {
                                target.is_done = newStatus
                                (context as? MainActivity)?.refreshTabs()
                            } else {
                                Toast.makeText(context, "Gagal memperbarui status", Toast.LENGTH_SHORT).show()
                                notifyDataSetChanged()
                            }
                        } catch (e: Exception) {
                            Log.e("cekparams", e.message.toString())
                            notifyDataSetChanged()
                        }
                    },
                    { error ->
                        Log.e("cekparams", error.message.toString())
                        Toast.makeText(context, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
                        notifyDataSetChanged()
                    }
                ) {
                    override fun getParams(): MutableMap<String, String> {
                        val params = HashMap<String, String>()
                        params["id"] = target.id.toString()
                        params["mode"] = "toggle"
                        params["is_done"] = newStatus.toString()
                        return params
                    }
                }
                q.add(stringRequest)
            }

            root.setOnClickListener {
                val currentPos = holder.bindingAdapterPosition
                if (currentPos == RecyclerView.NO_POSITION) return@setOnClickListener
                val intent = Intent(context, NoteDetailActivity::class.java)
                intent.putExtra(NoteDetailActivity.EXTRA_NOTE, notes[currentPos])
                context.startActivity(intent)
            }
        }
    }

    override fun getItemCount(): Int {
        return notes.size
    }

    fun updateData(newNotes: List<Note>) {
        notes.clear()
        notes.addAll(newNotes)
        notifyDataSetChanged()
    }
}