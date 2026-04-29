package com.appcondominio

import com.google.firebase.firestore.DocumentId

// Corrigido: 'val id' mudou para 'var id'
data class Reserva(
    @DocumentId // Pega o ID do documento do Firebase
    var id: String = "", // <- A CORREÇÃO ESTÁ AQUI
    val area: String = "",
    val data: String = "",
    val morador: Usuario? = null, // O morador que fez a reserva
    var status: String = "pendente"
)