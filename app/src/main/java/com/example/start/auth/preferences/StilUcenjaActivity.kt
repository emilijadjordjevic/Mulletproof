package com.example.start.auth.preferences

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.example.start.auth.preferences.adapters.AktivnostiAdapter
import com.example.start.auth.preferences.viewmodels.OptionsViewModel
import com.example.start.R
import com.example.start.home.homepage.HomeActivity
import com.example.start.home.settings.PodesavanjaActivity
import com.example.start.home.settings.PodesavanjaFragment
import com.google.android.material.button.MaterialButton
import kotlin.getValue

class StilUcenjaActivity : AppCompatActivity() {
    private lateinit var adapter: AktivnostiAdapter
    private val viewModel: OptionsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stil_ucenja)

        val rv = findViewById<RecyclerView>(R.id.rvActivities)
        val sledece = findViewById<MaterialButton>(R.id.btnNext)
        val preskoci = findViewById<TextView>(R.id.tvSkip)

        rv.layoutManager = GridLayoutManager(this, 3)

        viewModel.options.observe(this) { list ->
            adapter = AktivnostiAdapter(list)
            rv.adapter = adapter
        }

        viewModel.load(categoryId = 3)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener {

            onBackPressedDispatcher.onBackPressed()
        }

        sledece.setOnClickListener {
            if (!adapter.hasSelection()) {
                Toast.makeText(this, getString(R.string.izaberi_jednu_akt), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
//
//            val selectedIds = adapter.getSelectedIds()
//            Log.d("SELECTED_IDS", selectedIds.toString())
//
//
//            val intent = Intent(this, HomeActivity::class.java)
//            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
//            startActivity(intent)

            val finalIds = intent.getIntegerArrayListExtra("all_ids") ?: arrayListOf()
            finalIds.addAll(adapter.getSelectedIds())
            Log.d("Options_vm", finalIds.toString())
            saveAndFinish(finalIds)
        }

        preskoci.setOnClickListener {
//            startActivity(Intent(this, HomeActivity::class.java))
                val previousIds = intent.getIntegerArrayListExtra("all_ids") ?: arrayListOf()


                saveAndFinish(previousIds)
        }
    }
    private fun saveAndFinish(allIds: List<Int>) {

        findViewById<MaterialButton>(R.id.btnNext).isEnabled = false

        viewModel.saveUserOptions(allIds) { uspeh ->
            if (uspeh) {
                val intent = Intent(this, HomeActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            } else {
                findViewById<MaterialButton>(R.id.btnNext).isEnabled = true
                Toast.makeText(this, getString(R.string.greska_cuvanje_pref), Toast.LENGTH_SHORT).show()
            }
        }
    }
}