package com.example.projectapplication

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projectapplication.databinding.ActivityViewEntriesBinding

class ViewEntriesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityViewEntriesBinding
    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: UserAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityViewEntriesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)
        val users = dbHelper.getAllUsers()

        adapter = UserAdapter(users)
        binding.rvUsers.layoutManager = LinearLayoutManager(this)
        binding.rvUsers.adapter = adapter

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val filteredUsers = dbHelper.getAllUsers(s.toString())
                adapter.updateList(filteredUsers)
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }
}
