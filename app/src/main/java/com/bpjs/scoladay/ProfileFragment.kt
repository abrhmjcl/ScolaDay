package com.bpjs.scoladay

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.bpjs.scoladay.databinding.FragmentProfileBinding

class ProfileFragment : Fragment() {
    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private var activeSummaryText = "Total: 0 Aktif • 0 Selesai"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val act = activity ?: return

        val prefs = act.getSharedPreferences(act.packageName, Context.MODE_PRIVATE)
        val userName = prefs.getString(IntroActivity.USER_NAME, "Mahasiswa") ?: "Mahasiswa"
        val userBirthdate = prefs.getString(IntroActivity.USER_DOB, "-") ?: "-"

        binding.txtProfileName.text = userName
        binding.txtProfileBirthdate.text = "Tanggal Lahir: $userBirthdate"

        binding.btnEditProfile.setOnClickListener {
            val intent = Intent(act, IntroActivity::class.java)
            intent.putExtra(IntroActivity.EDIT_MODE, true)
            startActivity(intent)
        }

        binding.btnShareProgress.setOnClickListener {
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Halo! Ini ringkasan progress ScolaDay milik $userName -> $activeSummaryText"
                )
                type = "text/plain"
            }
            val shareIntent = Intent.createChooser(sendIntent, "Bagikan Progress")
            startActivity(shareIntent)
        }

        (activity as? MainActivity)?.let { refreshData(it.notes) }
    }

    fun refreshData(allNotes: List<Note>) {
        if (_binding == null) return
        val activeCount = allNotes.filter { it.is_done == 0 }.size
        val doneCount = allNotes.filter { it.is_done == 1 }.size
        activeSummaryText = "Total: $activeCount Aktif • $doneCount Selesai"
        binding.txtProfileSummary.text = activeSummaryText
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}