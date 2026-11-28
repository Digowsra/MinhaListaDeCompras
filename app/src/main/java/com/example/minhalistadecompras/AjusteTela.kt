package com.example.minhalistadecompras

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

fun ajustarBarrasSistema(view: View) {

    val esquerdaOriginal = view.paddingLeft
    val topoOriginal = view.paddingTop
    val direitaOriginal = view.paddingRight
    val baixoOriginal = view.paddingBottom

    ViewCompat.setOnApplyWindowInsetsListener(view) {
            tela, insets ->

        val barras = insets.getInsets(
            WindowInsetsCompat.Type.systemBars()
        )

        tela.setPadding(
            esquerdaOriginal + barras.left,
            topoOriginal + barras.top,
            direitaOriginal + barras.right,
            baixoOriginal + barras.bottom
        )

        insets
    }

    ViewCompat.requestApplyInsets(view)
}
