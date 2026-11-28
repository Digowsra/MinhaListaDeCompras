package com.example.minhalistadecompras

import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

class ItensActivity : AppCompatActivity() {

    private lateinit var banco: DatabaseHelper
    private lateinit var layoutItens: LinearLayout
    private lateinit var txtSemItens: TextView

    private var listaId: Long = -1L

    private val formatoMoeda =
        NumberFormat.getCurrencyInstance(
            Locale("pt", "BR")
        )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_itens)

        ajustarBarrasSistema(
            findViewById(android.R.id.content)
        )

        findViewById<Button>(R.id.btnVoltar).setOnClickListener {
            finish()
        }

        banco = DatabaseHelper(this)

        listaId = intent.getLongExtra("LISTA_ID", -1L)
        val nomeLista =
            intent.getStringExtra("LISTA_NOME") ?: "Lista"

        if (listaId == -1L) {
            Toast.makeText(
                this,
                "Lista inválida!",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        findViewById<TextView>(
            R.id.txtTituloLista
        ).text = nomeLista

        layoutItens = findViewById(R.id.layoutItens)
        txtSemItens = findViewById(R.id.txtSemItens)

        findViewById<Button>(
            R.id.btnAdicionarItem
        ).setOnClickListener {
            abrirCadastroItem()
        }

        findViewById<Button>(
            R.id.btnResumo
        ).setOnClickListener {

            mostrarResumo()
        }

        atualizarItens()
    }

    private fun abrirCadastroItem() {

        val formulario = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 10, 40, 10)
        }

        val campoNome = EditText(this).apply {
            hint = "Nome do produto"
            setSingleLine(true)
        }

        val campoQuantidade = EditText(this).apply {
            hint = "Quantidade"
            inputType = InputType.TYPE_CLASS_NUMBER
        }

        val campoEsperado = EditText(this).apply {
            hint = "Valor esperado (ex.: 12,50)"
            inputType = InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL
        }

        val campoReal = EditText(this).apply {
            hint = "Valor real (opcional)"
            inputType = InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL
        }

        formulario.addView(campoNome)
        formulario.addView(campoQuantidade)
        formulario.addView(campoEsperado)
        formulario.addView(campoReal)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Adicionar produto")
            .setView(formulario)
            .setPositiveButton("Adicionar", null)
            .setNegativeButton("Cancelar", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener {

                val nome = campoNome.text.toString().trim()

                val quantidade =
                    campoQuantidade.text.toString().toIntOrNull()

                if (nome.isEmpty()) {
                    campoNome.error = "Informe o nome"
                    return@setOnClickListener
                }

                if (quantidade == null || quantidade <= 0) {
                    campoQuantidade.error =
                        "Informe uma quantidade válida"
                    return@setOnClickListener
                }

                val esperadoTexto =
                    campoEsperado.text.toString().trim()

                val realTexto =
                    campoReal.text.toString().trim()

                val esperado = converterCentavos(esperadoTexto)
                val real = converterCentavos(realTexto)

                if (esperadoTexto.isNotEmpty() &&
                    esperado == null) {
                    campoEsperado.error = "Valor inválido"
                    return@setOnClickListener
                }

                if (realTexto.isNotEmpty() && real == null) {
                    campoReal.error = "Valor inválido"
                    return@setOnClickListener
                }

                val resultado = banco.inserirItem(
                    listaId,
                    nome,
                    quantidade,
                    esperado,
                    real
                )

                if (resultado != -1L) {
                    atualizarItens()
                    dialog.dismiss()
                } else {
                    Toast.makeText(
                        this,
                        "Erro ao salvar produto",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        dialog.show()
    }

    private fun converterCentavos(texto: String): Long? {

        if (texto.isBlank()) return null

        return try {
            val valor = BigDecimal(
                texto.replace(",", ".")
            )

            if (valor.signum() < 0 || valor.scale() > 2)
                return null

            valor.movePointRight(2).longValueExact()

        } catch (e: Exception) {
            null
        }
    }

    private fun formatarValor(centavos: Long?): String {

        if (centavos == null) return "Não informado"

        return formatoMoeda.format(
            BigDecimal.valueOf(centavos, 2)
        )
    }

    private fun atualizarItens() {

        layoutItens.removeAllViews()

        val itens = banco.buscarItens(listaId)

        txtSemItens.visibility =
            if (itens.isEmpty()) View.VISIBLE
            else View.GONE

        for (item in itens) {


            val texto = TextView(this)

            texto.text = """
    ${item.nome}  ✎

    Quantidade: ${item.quantidade}

    Valor esperado: ${formatarValor(item.valorEsperado)}
    Valor real: ${formatarValor(item.valorReal)}

    Toque para editar ou excluir
""".trimIndent()

            texto.textSize = 16f

            texto.setTextColor(
                android.graphics.Color.rgb(34, 34, 34)
            )

            val espacamento =
                (16 * resources.displayMetrics.density).toInt()

            texto.setPadding(
                espacamento,
                espacamento,
                espacamento,
                espacamento
            )

            val fundo = android.graphics.drawable.GradientDrawable()

            fundo.setColor(android.graphics.Color.WHITE)

            fundo.cornerRadius =
                12 * resources.displayMetrics.density

            texto.background = fundo

            texto.elevation =
                3 * resources.displayMetrics.density

            texto.isClickable = true
            texto.isFocusable = true


            val parametros = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            parametros.bottomMargin =
                (12 * resources.displayMetrics.density).toInt()

            texto.setOnClickListener {
                mostrarOpcoesItem(item)
            }


            layoutItens.addView(texto, parametros)
        }
    }

    private fun mostrarResumo() {

        val itens = banco.buscarItens(listaId)

        var totalEsperado = 0L
        var totalReal = 0L
        var pendentesEsperado = 0
        var pendentesReal = 0

        for (item in itens) {

            if (item.valorEsperado != null) {
                totalEsperado +=
                    item.valorEsperado * item.quantidade
            } else {
                pendentesEsperado++
            }

            if (item.valorReal != null) {
                totalReal +=
                    item.valorReal * item.quantidade
            } else {
                pendentesReal++
            }
        }

        AlertDialog.Builder(this)
            .setTitle("Resumo da lista")
            .setMessage(
                """
                Total esperado: ${formatarValor(totalEsperado)}

                Total real registrado: ${formatarValor(totalReal)}

                Itens sem valor esperado: $pendentesEsperado
                Itens sem valor real: $pendentesReal
                """.trimIndent()
            )
            .setPositiveButton("Fechar", null)
            .show()
    }

    override fun onDestroy() {
        banco.close()
        super.onDestroy()
    }


    private fun mostrarOpcoesItem(item: ItemCompra) {

        val opcoes = arrayOf(
            "Editar produto",
            "Excluir produto"
        )

        AlertDialog.Builder(this)
            .setTitle(item.nome)
            .setItems(opcoes) { _, opcao ->

                when (opcao) {

                    0 -> abrirEdicaoItem(item)

                    1 -> confirmarExclusaoItem(item)
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }


    private fun abrirEdicaoItem(item: ItemCompra) {

        val formulario = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 10, 40, 10)
        }

        val campoNome = EditText(this).apply {
            hint = "Nome do produto"
            setText(item.nome)
            setSingleLine(true)
        }

        val campoQuantidade = EditText(this).apply {
            hint = "Quantidade"
            inputType = InputType.TYPE_CLASS_NUMBER
            setText(item.quantidade.toString())
        }

        val campoEsperado = EditText(this).apply {
            hint = "Valor esperado"
            inputType = InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL

            if (item.valorEsperado != null) {
                setText(
                    BigDecimal.valueOf(
                        item.valorEsperado,
                        2
                    ).toPlainString()
                )
            }
        }

        val campoReal = EditText(this).apply {
            hint = "Valor real"
            inputType = InputType.TYPE_CLASS_NUMBER or
                    InputType.TYPE_NUMBER_FLAG_DECIMAL

            if (item.valorReal != null) {
                setText(
                    BigDecimal.valueOf(
                        item.valorReal,
                        2
                    ).toPlainString()
                )
            }
        }

        formulario.addView(campoNome)
        formulario.addView(campoQuantidade)
        formulario.addView(campoEsperado)
        formulario.addView(campoReal)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Editar produto")
            .setView(formulario)
            .setPositiveButton("Salvar", null)
            .setNegativeButton("Cancelar", null)
            .create()

        dialog.setOnShowListener {

            dialog.getButton(
                AlertDialog.BUTTON_POSITIVE
            ).setOnClickListener {

                val nome = campoNome.text.toString().trim()

                val quantidade =
                    campoQuantidade.text.toString().toIntOrNull()

                if (nome.isEmpty()) {
                    campoNome.error = "Informe o nome"
                    return@setOnClickListener
                }

                if (quantidade == null || quantidade <= 0) {
                    campoQuantidade.error =
                        "Informe uma quantidade válida"
                    return@setOnClickListener
                }

                val esperadoTexto =
                    campoEsperado.text.toString().trim()

                val realTexto =
                    campoReal.text.toString().trim()

                val esperado = converterCentavos(esperadoTexto)
                val real = converterCentavos(realTexto)

                if (esperadoTexto.isNotEmpty() &&
                    esperado == null) {

                    campoEsperado.error = "Valor inválido"
                    return@setOnClickListener
                }

                if (realTexto.isNotEmpty() && real == null) {

                    campoReal.error = "Valor inválido"
                    return@setOnClickListener
                }

                val sucesso = banco.atualizarItem(
                    item.id,
                    nome,
                    quantidade,
                    esperado,
                    real
                )

                if (sucesso) {

                    atualizarItens()

                    Toast.makeText(
                        this,
                        "Produto atualizado!",
                        Toast.LENGTH_SHORT
                    ).show()

                    dialog.dismiss()

                } else {

                    Toast.makeText(
                        this,
                        "Erro ao atualizar produto",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        dialog.show()
    }


    private fun confirmarExclusaoItem(item: ItemCompra) {

        AlertDialog.Builder(this)
            .setTitle("Excluir produto")
            .setMessage(
                "Deseja realmente excluir '${item.nome}'?"
            )
            .setPositiveButton("Excluir") { _, _ ->

                val sucesso = banco.excluirItem(item.id)

                if (sucesso) {

                    atualizarItens()

                    Toast.makeText(
                        this,
                        "Produto excluído!",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    Toast.makeText(
                        this,
                        "Erro ao excluir produto",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }


}