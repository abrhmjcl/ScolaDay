package com.bpjs.scoladay

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.bpjs.scoladay.databinding.FragmentDailyBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DailyFragment : Fragment() {
    private var _binding: FragmentDailyBinding? = null
    private val binding get() = _binding!!
    private lateinit var noteAdapter: NoteAdapter
    private var selectedCategory = "Semua"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDailyBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = activity ?: return

        val prefs = act.getSharedPreferences(act.packageName, Context.MODE_PRIVATE)
        val userName = prefs.getString(IntroActivity.USER_NAME, "Mahasiswa") ?: "Mahasiswa"
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val greetingWord = when {
            hour < 12 -> "Good morning"
            hour < 18 -> "Good afternoon"
            else -> "Good evening"
        }
        binding.txtGreeting.text = "$greetingWord, $userName!"

        val dateFormat = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())
        binding.txtTodayDate.text = dateFormat.format(Calendar.getInstance().time)

        val filterAdapter = ArrayAdapter(act, android.R.layout.simple_spinner_item, NoteData.dailyFilters)
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerDailyFilter.adapter = filterAdapter

        binding.spinnerDailyFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedCategory = NoteData.dailyFilters[position]
                (activity as? MainActivity)?.let { refreshData(it.notes) }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        noteAdapter = NoteAdapter(ArrayList())
        binding.recDaily.layoutManager = LinearLayoutManager(act)
        binding.recDaily.adapter = noteAdapter

        (activity as? MainActivity)?.let { refreshData(it.notes) }
    }

    fun refreshData(allNotes: List<Note>) {
        if (_binding == null) return
        val dailyAll = allNotes.filter { it.type == "DAILY" }
        val activeCount = dailyAll.filter { it.is_done == 0 }.size
        val doneCount = dailyAll.filter { it.is_done == 1 }.size
        binding.txtDailySummary.text = "$activeCount Aktif • $doneCount Selesai"

        val filtered = if (selectedCategory == "Semua") {
            dailyAll
        } else {
            dailyAll.filter { it.category == selectedCategory }
        }
        noteAdapter.updateData(filtered)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}