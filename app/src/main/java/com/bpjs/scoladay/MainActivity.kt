package com.bpjs.scoladay

import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.bpjs.scoladay.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.json.JSONObject

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val fragments: ArrayList<Fragment> = ArrayList()
    private val dailyFragment = DailyFragment()
    private val academicFragment = AcademicFragment()
    private val profileFragment = ProfileFragment()

    var notes: ArrayList<Note> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbarMain)

        fragments.add(dailyFragment)
        fragments.add(academicFragment)
        fragments.add(profileFragment)

        binding.viewPagerMain.adapter = ViewPagerAdapter(this, fragments)

        binding.viewPagerMain.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                binding.bottomNavMain.selectedItemId =
                    binding.bottomNavMain.menu.getItem(position).itemId

                if (position == 2) {
                    binding.fabAddNote.visibility = View.GONE
                } else {
                    binding.fabAddNote.visibility = View.VISIBLE
                }
            }
        })

        binding.bottomNavMain.setOnItemSelectedListener {
            binding.viewPagerMain.currentItem = when (it.itemId) {
                R.id.itemDaily -> 0
                R.id.itemAcademic -> 1
                R.id.itemProfile -> 2
                else -> 0
            }
            true
        }

        binding.fabAddNote.setOnClickListener {
            val type = if (binding.viewPagerMain.currentItem == 1) "ACADEMIC" else "DAILY"
            val dialog = AddNoteFragment.newInstance(type)
            dialog.show(supportFragmentManager, "addNote")
        }
    }

    override fun onResume() {
        super.onResume()
        loadNotes()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.toolbar_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.itemInfo -> {
                val activeCount = notes.filter { it.is_done == 0 }.size
                val doneCount = notes.filter { it.is_done == 1 }.size
                Snackbar.make(
                    binding.root,
                    "ScolaDay BPJS • $activeCount aktif, $doneCount selesai",
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        }
        return super.onOptionsItemSelected(item)
    }

    fun loadNotes() {
        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/scoladay/getnotes.php"

        val stringRequest = StringRequest(
            Request.Method.POST,
            url,
            { response ->
                Log.d("apiresult", response)
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS") {
                        val data = obj.getJSONArray("data")
                        val sType = object : TypeToken<List<Note>>() {}.type
                        val parsed: List<Note> = Gson().fromJson(data.toString(), sType)
                        notes = ArrayList(parsed)
                        refreshTabs()
                    }
                } catch (e: Exception) {
                    Log.e("apiresult", e.message.toString())
                }
            },
            { error ->
                Log.e("apiresult", error.message.toString())
                Toast.makeText(this, "Gagal memuat data dari server", Toast.LENGTH_SHORT).show()
            }
        )
        q.add(stringRequest)
    }

    fun refreshTabs() {
        dailyFragment.refreshData(notes)
        academicFragment.refreshData(notes)
        profileFragment.refreshData(notes)
    }
}