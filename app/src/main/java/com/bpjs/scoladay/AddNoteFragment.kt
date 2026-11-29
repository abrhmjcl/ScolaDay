package com.bpjs.scoladay

import android.app.DatePickerDialog
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.DatePicker
import android.widget.Toast
import androidx.core.graphics.drawable.toDrawable
import androidx.core.os.BundleCompat
import androidx.fragment.app.DialogFragment
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.bpjs.scoladay.databinding.FragmentAddNoteBinding
import com.squareup.picasso.Picasso
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddNoteFragment : DialogFragment() {
    private var _binding: FragmentAddNoteBinding? = null
    private val binding get() = _binding!!
    private var noteType: String = "DAILY"
    private var existingNote: Note? = null

    companion object {
        private const val ARG_TYPE = "type"
        private const val ARG_NOTE = "note"

        @JvmStatic
        fun newInstance(noteType: String, existingNote: Note? = null) =
            AddNoteFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_TYPE, noteType)
                    if (existingNote != null) {
                        putParcelable(ARG_NOTE, existingNote)
                    }
                }
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            noteType = it.getString(ARG_TYPE, "DAILY")
            existingNote = BundleCompat.getParcelable(it, ARG_NOTE, Note::class.java)
            existingNote?.let { item -> noteType = item.type }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddNoteBinding.inflate(inflater, container, false)
        dialog?.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val act = activity ?: return
        val isAcademic = noteType == "ACADEMIC"
        val isEdit = existingNote != null

        val subjectAdapter = ArrayAdapter(act, android.R.layout.simple_spinner_item, NoteData.subjects)
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerSubject.adapter = subjectAdapter

        if (isAcademic) {
            binding.txtDialogHeaderTitle.text = if (isEdit) "Edit Academic Task" else "Add Academic Task"
            binding.layoutNoteTitle.hint = "Task Name"
            binding.groupAcademicFields.visibility = View.VISIBLE
            binding.lblRadioSection.text = "Tingkat Prioritas"
            binding.rbOpt1.text = "Normal"
            binding.rbOpt2.text = "Important"
            binding.rbOpt3.text = "Urgent"
            binding.cbMarkedFlag.text = "Tugas Kelompok (Group)"
        } else {
            binding.txtDialogHeaderTitle.text = if (isEdit) "Edit Daily Plan" else "Add Daily Plan"
            binding.layoutNoteTitle.hint = "Plan Name"
            binding.groupAcademicFields.visibility = View.GONE
            binding.lblRadioSection.text = "Waktu Kegiatan"
            binding.rbOpt1.text = "Morning"
            binding.rbOpt2.text = "Afternoon"
            binding.rbOpt3.text = "Evening"
            binding.cbMarkedFlag.text = "Rutinitas Harian (Routine)"
        }

        existingNote?.let { item ->
            binding.txtNoteTitle.setText(item.title)
            binding.txtNoteDesc.setText(item.note)
            binding.txtDeadline.setText(item.due_date)
            binding.cbMarkedFlag.isChecked = item.is_marked == 1
            binding.txtImageUrl.setText(item.image_url)

            if (isAcademic) {
                val subjectIdx = NoteData.subjects.indexOf(item.subject)
                if (subjectIdx >= 0) {
                    binding.spinnerSubject.setSelection(subjectIdx)
                }
            }

            when (item.category) {
                binding.rbOpt1.text.toString() -> binding.rbOpt1.isChecked = true
                binding.rbOpt2.text.toString() -> binding.rbOpt2.isChecked = true
                binding.rbOpt3.text.toString() -> binding.rbOpt3.isChecked = true
            }

            if (item.image_url.isNotEmpty()) {
                loadPreviewUrl(item.image_url)
            }
        }

        binding.txtDeadline.setOnClickListener { showDatePickerDialog() }
        binding.layoutDeadline.setEndIconOnClickListener { showDatePickerDialog() }

        binding.txtImageUrl.setOnKeyListener { _, keyCode, _ ->
            if (keyCode == KeyEvent.KEYCODE_ENTER) {
                val url = binding.txtImageUrl.text.toString().trim()
                loadPreviewUrl(url)
                true
            } else {
                false
            }
        }

        binding.btnDialogClose.setOnClickListener { dismiss() }
        binding.btnDialogCancel.setOnClickListener { dismiss() }
        binding.btnDialogSave.setOnClickListener { saveNote() }
    }

    private fun loadPreviewUrl(url: String) {
        val ctx = context ?: return
        if (url.isEmpty()) {
            binding.imgUrlPreview.visibility = View.GONE
            return
        }
        binding.imgUrlPreview.visibility = View.VISIBLE
        binding.imgUrlPreview.setImageResource(R.drawable.baseline_image_24)
        val builder = Picasso.Builder(ctx)
        builder.listener { _, _, exception -> exception.printStackTrace() }
        builder.build().load(url).into(binding.imgUrlPreview)
    }

    private fun showDatePickerDialog() {
        val act = activity ?: return
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            act,
            { _: DatePicker?, selectedYear: Int, selectedMonth: Int, selectedDay: Int ->
                val selectedDate = Calendar.getInstance()
                selectedDate.set(selectedYear, selectedMonth, selectedDay)
                val displayFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                binding.txtDeadline.setText(displayFormat.format(selectedDate.time))
            },
            year,
            month,
            day
        )
        datePickerDialog.show()
    }

    private fun saveNote() {
        val act = activity ?: return
        val title = binding.txtNoteTitle.text.toString().trim()
        val noteDesc = binding.txtNoteDesc.text.toString().trim()
        val imageUrl = binding.txtImageUrl.text.toString().trim()
        val isAcademic = noteType == "ACADEMIC"

        if (title.isEmpty()) {
            binding.layoutNoteTitle.error = "Judul wajib diisi"
            return
        } else {
            binding.layoutNoteTitle.error = null
        }

        val dueDateValue = if (isAcademic) {
            val d = binding.txtDeadline.text.toString().trim()
            if (d.isEmpty()) {
                binding.layoutDeadline.error = "Tanggal deadline wajib dipilih"
                return
            } else {
                binding.layoutDeadline.error = null
                d
            }
        } else {
            val todayFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            if (existingNote != null && existingNote!!.due_date.isNotEmpty()) {
                existingNote!!.due_date
            } else {
                todayFormat.format(Calendar.getInstance().time)
            }
        }

        val categoryValue = when (binding.rgOption.checkedRadioButtonId) {
            R.id.rbOpt1 -> binding.rbOpt1.text.toString()
            R.id.rbOpt2 -> binding.rbOpt2.text.toString()
            R.id.rbOpt3 -> binding.rbOpt3.text.toString()
            else -> binding.rbOpt1.text.toString()
        }
        val subject = if (isAcademic) NoteData.subjects[binding.spinnerSubject.selectedItemPosition] else "-"
        val markedFlag = if (binding.cbMarkedFlag.isChecked) "1" else "0"
        val currentDone = (existingNote?.is_done ?: 0).toString()

        val isEdit = existingNote != null
        val endpoint = if (isEdit) {
            "http://10.0.2.2/scoladay/editnote.php"
        } else {
            "http://10.0.2.2/scoladay/insertnote.php"
        }

        val q = Volley.newRequestQueue(act)
        val stringRequest = object : StringRequest(
            Request.Method.POST,
            endpoint,
            { response ->
                Log.d("apiresult", response)
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS") {
                        Toast.makeText(act, if (isEdit) "Catatan diperbarui" else "Catatan disimpan", Toast.LENGTH_SHORT).show()
                        (act as? MainActivity)?.loadNotes()
                        (act as? NoteDetailActivity)?.finish()
                        dismiss()
                    } else {
                        Toast.makeText(act, obj.optString("message", "Gagal menyimpan"), Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(act, "Format respon server tidak valid", Toast.LENGTH_SHORT).show()
                }
            },
            { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(act, "Gagal terhubung ke server", Toast.LENGTH_SHORT).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                if (isEdit) {
                    params["id"] = existingNote!!.id.toString()
                    params["mode"] = "full"
                } else {
                    params["type"] = noteType
                }
                params["title"] = title
                params["note"] = noteDesc
                params["subject"] = subject
                params["category"] = categoryValue
                params["due_date"] = dueDateValue
                params["is_marked"] = markedFlag
                params["is_done"] = currentDone
                params["image_url"] = imageUrl
                return params
            }
        }
        q.add(stringRequest)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}