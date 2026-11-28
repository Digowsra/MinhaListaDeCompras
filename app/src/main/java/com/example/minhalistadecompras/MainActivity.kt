package com.example.minhalistadecompras

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        ajustarBarrasSistema(
            findViewById(android.R.id.content)
        )

        // Componentes da tela
        val edtUsuario = findViewById<EditText>(R.id.edtUsuario)
        val edtSenha = findViewById<EditText>(R.id.edtSenha)
        val btnEntrar = findViewById<Button>(R.id.btnEntrar)

        // Ação do botão Entrar
        btnEntrar.setOnClickListener {

            val usuario = edtUsuario.text.toString().trim()
            val senha = edtSenha.text.toString()

            if (usuario.isEmpty() || senha.isEmpty()) {

                Toast.makeText(
                    this,
                    "Preencha todos os campos!",
                    Toast.LENGTH_SHORT
                ).show()

            } else if (usuario == "admin" && senha == "123456") {

                Toast.makeText(
                    this,
                    "Login realizado com sucesso!",
                    Toast.LENGTH_SHORT
                ).show()

                val intent = Intent(this, ListasActivity::class.java)
                startActivity(intent)
                finish()

            } else {

                Toast.makeText(
                    this,
                    "Usuário ou senha incorretos!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
