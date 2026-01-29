package com.example.start.auth.preferences

import android.os.Bundle
import android.content.Intent
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import android.util.Log
import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.button.MaterialButton
import androidx.activity.viewModels
import com.example.start.auth.preferences.adapters.AktivnostiAdapter
import com.example.start.auth.preferences.viewmodels.OptionsViewModel
import com.example.start.R

class TipoviActivity : AppCompatActivity() {

    private lateinit var adapter: AktivnostiAdapter
    private val viewModel: OptionsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tipovi_aktivnosti)

        val rv = findViewById<RecyclerView>(R.id.rvActivities)
        val sledece = findViewById<MaterialButton>(R.id.btnNext)
        val preskoci = findViewById<TextView>(R.id.tvSkip)

        rv.layoutManager = GridLayoutManager(this, 3)

        viewModel.options.observe(this) { list ->
            adapter = AktivnostiAdapter(list)
            rv.adapter = adapter
        }

        viewModel.load(categoryId = 1)

        sledece.setOnClickListener {
            if (!adapter.hasSelection()) {
                Toast.makeText(this, getString(R.string.izaberi_jednu_akt), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val intent = Intent(this, AkademskaInteresovanjaActivity::class.java)

            Log.d("Options_vm", ArrayList(adapter.getSelectedIds()).toString())

            intent.putIntegerArrayListExtra("all_ids", ArrayList(adapter.getSelectedIds()))
            startActivity(intent)
        }

        preskoci.setOnClickListener {
            startActivity(Intent(this, AkademskaInteresovanjaActivity::class.java))
        }
    }
}

