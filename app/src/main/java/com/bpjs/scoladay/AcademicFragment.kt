package com.bpjs.scoladay

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.bpjs.scoladay.databinding.FragmentAcademicBinding

class AcademicFragment : Fragment() {
    private var _binding: FragmentAcademicBinding? = null
    private val binding get() = _binding!!
    private lateinit var noteAdapter: NoteAdapter
    private var selectedSubject = "Semua"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAcademicBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = activity ?: return

        val filterAdapter = ArrayAdapter(act, android.R.layout.simple_spinner_item, NoteData.academicFilters)
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerAcademicFilter.adapter = filterAdapter

        binding.spinnerAcademicFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedSubject = NoteData.academicFilters[position]
                (activity as? MainActivity)?.let { refreshData(it.notes) }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        noteAdapter = NoteAdapter(ArrayList())
        binding.recAcademic.layoutManager = LinearLayoutManager(act)
        binding.recAcademic.adapter = noteAdapter

        (activity as? MainActivity)?.let { refreshData(it.notes) }
    }

    fun refreshData(allNotes: List<Note>) {
        if (_binding == null) return
        val academicAll = allNotes.filter { it.type == "ACADEMIC" }
        val activeCount = academicAll.filter { it.is_done == 0 }.size
        val doneCount = academicAll.filter { it.is_done == 1 }.size
        binding.txtAcademicSummary.text = "$activeCount Aktif • $doneCount Selesai"

        val filtered = if (selectedSubject == "Semua") {
            academicAll
        } else {
            academicAll.filter { it.subject == selectedSubject }
        }
        noteAdapter.updateData(filtered)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}