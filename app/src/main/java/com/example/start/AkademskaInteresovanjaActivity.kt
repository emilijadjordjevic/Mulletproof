package com.example.start

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.google.android.flexbox.FlexboxLayoutManager
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexWrap
import com.google.android.flexbox.JustifyContent
import android.util.Log
import androidx.recyclerview.widget.GridLayoutManager
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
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

        viewModel.options.observe(this) { list ->
            adapter = AktivnostiAdapter(list)
            rv.adapter = adapter
        }

        viewModel.load(categoryId = 2)

        sledece.setOnClickListener {
            if (!adapter.hasSelection()) {
                Toast.makeText(this, "Izaberite barem jednu aktivnost", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedIds = adapter.getSelectedIds()
            Log.d("SELECTED_IDS", selectedIds.toString())

            startActivity(Intent(this, StilUcenjaActivity::class.java))
        }

        preskoci.setOnClickListener {
            startActivity(Intent(this, StilUcenjaActivity::class.java))
        }
    }
}
