package com.example.start.auth.preferences

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import android.util.Log
import android.widget.ImageView
import androidx.recyclerview.widget.GridLayoutManager
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import com.example.start.auth.preferences.adapters.AktivnostiAdapter
import com.example.start.auth.preferences.viewmodels.OptionsViewModel
import com.example.start.R
import com.google.android.material.button.MaterialButton
import kotlin.getValue

class AkademskaInteresovanjaActivity : AppCompatActivity(){
    private lateinit var adapter: AktivnostiAdapter
    private val viewModel: OptionsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_akademska_interesovanja)

        val rv = findViewById<RecyclerView>(R.id.rvActivities)
        val sledece = findViewById<MaterialButton>(R.id.btnNext)
        val preskoci = findViewById<TextView>(R.id.tvSkip)

        rv.layoutManager = GridLayoutManager(this, 3)

        adapter = AktivnostiAdapter(emptyList())
        rv.adapter = adapter

        viewModel.options.observe(this) { list ->
//            adapter = AktivnostiAdapter(list)
//            rv.adapter = adapter
            adapter.submitList(list)
        }

        viewModel.load(categoryId = 2)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        btnBack.setOnClickListener {

            onBackPressedDispatcher.onBackPressed()
        }

        sledece.setOnClickListener {
            if (!adapter.hasSelection()) {
                Toast.makeText(this, getString(R.string.izaberi_jednu_akt), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val listFromFirst = intent.getIntegerArrayListExtra("all_ids") ?: arrayListOf()
            // Dodajemo ID-jeve iz drugog ekrana u istu listu
            listFromFirst.addAll(adapter.getSelectedIds())

            Log.d("Options_vm", listFromFirst.toString())

            val intent = Intent(this, StilUcenjaActivity::class.java)
            intent.putIntegerArrayListExtra("all_ids", listFromFirst)
            startActivity(intent)
        }

        preskoci.setOnClickListener {
//            startActivity(Intent(this, StilUcenjaActivity::class.java))

            val currentIds = intent.getIntegerArrayListExtra("all_ids") ?: arrayListOf()
            val intent = Intent(this, StilUcenjaActivity::class.java)
            intent.putIntegerArrayListExtra("all_ids", currentIds)
            startActivity(intent)
        }
    }
}
