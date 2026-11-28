package com.bpjs.scoladay

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.DatePicker
import androidx.appcompat.app.AppCompatActivity
import com.bpjs.scoladay.databinding.ActivityIntroBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class IntroActivity : AppCompatActivity() {
    private lateinit var binding: ActivityIntroBinding

    companion object {
        const val USER_NAME = "USER_NAME"
        const val USER_DOB = "USER_DOB"
        const val EDIT_MODE = "EDIT_MODE"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences(packageName, Context.MODE_PRIVATE)
        val savedName = prefs.getString(USER_NAME, "") ?: ""
        val isEditMode = intent.getBooleanExtra(EDIT_MODE, false)

        if (savedName.isNotEmpty() && !isEditMode) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        binding = ActivityIntroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (isEditMode) {
            binding.txtUserName.setText(savedName)
            binding.txtIntroDate.setText(prefs.getString(USER_DOB, ""))
            binding.btnIntroStart.text = "Simpan Profil"
        }

        binding.txtIntroDate.setOnClickListener { showDatePickerDialog() }
        binding.layoutIntroDate.setEndIconOnClickListener { showDatePickerDialog() }

        binding.btnIntroStart.setOnClickListener {
            val name = binding.txtUserName.text.toString().trim()
            val birthDate = binding.txtIntroDate.text.toString().trim()

            if (name.isEmpty()) {
                binding.layoutUserName.error = "Nama wajib diisi"
                return@setOnClickListener
            } else {
                binding.layoutUserName.error = null
            }

            if (birthDate.isEmpty()) {
                binding.layoutIntroDate.error = "Tanggal lahir wajib dipilih"
                return@setOnClickListener
            } else {
                binding.layoutIntroDate.error = null
            }

            val editor = prefs.edit()
            editor.putString(USER_NAME, name)
            editor.putString(USER_DOB, birthDate)
            editor.apply()

            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            this,
            { _: DatePicker?, selectedYear: Int, selectedMonth: Int, selectedDay: Int ->
                val selectedDate = Calendar.getInstance()
                selectedDate.set(selectedYear, selectedMonth, selectedDay)

                val displayFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                binding.txtIntroDate.setText(displayFormat.format(selectedDate.time))

                val storageFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                binding.txtIntroDate.tag = storageFormat.format(selectedDate.time)
            },
            year,
            month,
            day
        )
        datePickerDialog.show()
    }
}