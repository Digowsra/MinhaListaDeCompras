package com.example.minhalistadecompras

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent

class ListasActivity : AppCompatActivity() {

    private lateinit var layoutListas: LinearLayout
    private lateinit var txtSemListas: TextView
    private lateinit var banco: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_listas)

        banco = DatabaseHelper(this)

        layoutListas = findViewById(R.id.layoutListas)
        txtSemListas = findViewById(R.id.txtSemListas)

        val btnAdicionarLista =
            findViewById<Button>(R.id.btnAdicionarLista)

        btnAdicionarLista.setOnClickListener {
            abrirJanelaCriarLista()
        }

        atualizarTela()
    }

    private fun abrirJanelaCriarLista() {

        val campoNome = EditText(this)
        campoNome.hint = "Nome da lista"
        campoNome.setSingleLine(true)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Criar nova lista")
            .setMessage("Digite o nome da sua lista:")
            .setView(campoNome)
            .setPositiveButton("Criar", null)
            .setNegativeButton("Cancelar", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener {

                val nome = campoNome.text.toString().trim()

                if (nome.isEmpty()) {

                    campoNome.error = "Digite um nome!"

                } else {

                    val id = banco.inserirLista(nome)

                    if (id != -1L) {

                        atualizarTela()

                        Toast.makeText(
                            this,
                            "Lista salva com sucesso!",
                            Toast.LENGTH_SHORT
                        ).show()

                        dialog.dismiss()

                    } else {

                        Toast.makeText(
                            this,
                            "Erro ao salvar a lista!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }

        dialog.show()
    }

    private fun atualizarTela() {

        layoutListas.removeAllViews()

        val listas = banco.buscarListas()

        txtSemListas.visibility =
            if (listas.isEmpty()) View.VISIBLE
            else View.GONE

        for ((id, nome) in listas) {

            val textoLista = TextView(this)


            textoLista.text = "$nome  ›"
            textoLista.textSize = 18f

            textoLista.setTextColor(
                android.graphics.Color.rgb(34, 34, 34)
            )

            val espacamento = (16 * resources.displayMetrics.density).toInt()

            textoLista.setPadding(
                espacamento,
                espacamento,
                espacamento,
                espacamento
            )

            val fundo = android.graphics.drawable.GradientDrawable()

            fundo.setColor(
                android.graphics.Color.WHITE
            )

            fundo.cornerRadius =
                12 * resources.displayMetrics.density

            textoLista.background = fundo

            textoLista.elevation =
                3 * resources.displayMetrics.density

            textoLista.isClickable = true
            textoLista.isFocusable = true

            val parametros = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            parametros.bottomMargin = 16


            textoLista.setOnClickListener {

                val intent = Intent(
                    this,
                    ItensActivity::class.java
                )

                intent.putExtra("LISTA_ID", id)
                intent.putExtra("LISTA_NOME", nome)

                startActivity(intent)
            }


            textoLista.setOnLongClickListener {

                confirmarExclusaoLista(id, nome)

                true
            }


            layoutListas.addView(textoLista, parametros)
        }
    }

    override fun onDestroy() {
        banco.close()
        super.onDestroy()
    }


    private fun confirmarExclusaoLista(
        id: Long,
        nome: String
    ) {

        AlertDialog.Builder(this)
            .setTitle("Excluir lista")
            .setMessage(
                "Deseja excluir a lista '$nome' e todos os seus produtos?"
            )
            .setPositiveButton("Excluir") { _, _ ->

                val sucesso = banco.excluirLista(id)

                if (sucesso) {

                    atualizarTela()

                    Toast.makeText(
                        this,
                        "Lista excluída!",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    Toast.makeText(
                        this,
                        "Erro ao excluir lista",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }


}