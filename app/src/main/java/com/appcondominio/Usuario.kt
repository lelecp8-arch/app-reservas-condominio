package com.appcondominio

import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.PropertyName // Importe esta linha

data class Usuario(
    val email: String = "",
    val apto: String = "",

    @get:Exclude // Para o Firebase ignorar o campo de senha
    val senha: String = "",

    // Esta linha mapeia o "admin" do Firebase para a variável "isAdmin"
    @get:PropertyName("admin") @set:PropertyName("admin")
    var isAdmin: Boolean = false
)