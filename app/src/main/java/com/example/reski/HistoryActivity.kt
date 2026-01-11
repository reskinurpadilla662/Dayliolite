package com.example.reski

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class HistoryActivity : AppCompatActivity() {

    private val DATABASE_URL =
        "https://dayliolite-eea30-default-rtdb.asia-southeast1.firebasedatabase.app"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        FirebaseApp.initializeApp(this)
        setContentView(R.layout.activity_history)

        val rv = findViewById<RecyclerView>(R.id.rvHistory)
        rv.layoutManager = LinearLayoutManager(this)

        val auth = FirebaseAuth.getInstance()
        val user = auth.currentUser

        if (user == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        val uid = user.uid

        val list = ArrayList<Mood>()
        val adapter = HistoryAdapter(list)
        rv.adapter = adapter

        val database = FirebaseDatabase.getInstance(DATABASE_URL)
        val ref = database
            .getReference("users")
            .child(uid)
            .child("moods")

        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                list.clear()
                for (data in snapshot.children) {
                    val mood = data.getValue(Mood::class.java)
                    mood?.key = data.key
                    mood?.let { list.add(it) }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        // 🔴 HAPUS DATA
        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            val selected = adapter.getSelectedMood()
            if (selected != null) {
                ref.child(selected.key!!).removeValue()
                Toast.makeText(this, "Data dihapus", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Pilih data dulu", Toast.LENGTH_SHORT).show()
            }
        }

        // 🟡 EDIT DATA (EDIT SESUNGGUHNYA)
        findViewById<Button>(R.id.btnEdit).setOnClickListener {
            val selected = adapter.getSelectedMood()
            if (selected == null) {
                Toast.makeText(this, "Pilih data dulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val input = EditText(this)
            input.setText(selected.note)

            AlertDialog.Builder(this)
                .setTitle("Edit Catatan")
                .setView(input)
                .setPositiveButton("Simpan") { _, _ ->
                    val newNote = input.text.toString()
                    ref.child(selected.key!!)
                        .child("note")
                        .setValue(newNote)
                    Toast.makeText(this, "Catatan diperbarui", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        // NAV
        findViewById<Button?>(R.id.navHome)?.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        findViewById<Button?>(R.id.navLogout)?.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }
}
