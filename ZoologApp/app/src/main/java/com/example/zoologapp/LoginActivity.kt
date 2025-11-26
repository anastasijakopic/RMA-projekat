package com.example.zoologapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val editTextUsername = findViewById<EditText>(R.id.editTextUsername)
        val editTextPassword = findViewById<EditText>(R.id.editTextPassword)
        val buttonLogin = findViewById<Button>(R.id.buttonLogin)

        buttonLogin.setOnClickListener {
            val username = editTextUsername.text.toString().trim() // trim() uklanja prazne karaktere na početku i kraju
            val password = editTextPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Molimo unesite korisničko ime i lozinku", Toast.LENGTH_SHORT).show()
            } else if (username == "user" && password == "password") {
                // Ako su login podaci tačni, prelazi na MainActivity
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish() // Zatvori LoginActivity da korisnik ne može da se vrati
            } else {
                // Ako login nije uspešan
                Toast.makeText(this, "Neispravno korisničko ime ili lozinka", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
