package com.appcondominio

import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObject
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object GerenciadorDados {

    private val auth = Firebase.auth
    private val db = Firebase.firestore

    private val usuariosRef = db.collection("usuarios")
    private val reservasRef = db.collection("reservas")

    var usuarioLogado: Usuario? = null
        private set

    // --- MÉTODOS DE AUTENTICAÇÃO ---

    suspend fun login(email: String, senha: String): Usuario? {
        return try {
            val authResult = auth.signInWithEmailAndPassword(email, senha).await()
            if (authResult.user != null) {
                val uid = authResult.user!!.uid
                val userDoc = usuariosRef.document(uid).get().await()
                usuarioLogado = userDoc.toObject<Usuario>()
                usuarioLogado
            } else {
                usuarioLogado = null
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            usuarioLogado = null
            null
        }
    }

    fun logout() {
        auth.signOut()
        usuarioLogado = null
    }

    // --- MELHORIA 2: MENSAGENS DE ERRO ESPECÍFICAS ---
    // Agora retorna uma String de resultado, em vez de Boolean
    suspend fun cadastrarMorador(email: String, apto: String, senha: String): String {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, senha).await()
            if (authResult.user != null) {
                val uid = authResult.user!!.uid
                val novoMorador = Usuario(email, apto, senha, false)
                usuariosRef.document(uid).set(novoMorador).await()
                "Sucesso" // Retorna "Sucesso"
            } else {
                "Erro: Não foi possível criar o usuário."
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Retorna a mensagem de erro específica
            when (e) {
                is FirebaseAuthWeakPasswordException -> "Erro: Senha fraca. Use 6+ caracteres."
                is FirebaseAuthInvalidCredentialsException -> "Erro: Email mal formatado."
                is FirebaseAuthUserCollisionException -> "Erro: Email já existe."
                else -> "Erro: ${e.message}"
            }
        }
    }
    // --- FIM DA MELHORIA 2 ---

    suspend fun criarAdminSeNaoExistir(email: String, senha: String) {
        try {
            login(email, senha)
            if (usuarioLogado == null && email == "sindico@condominio.com") {
                val authResult = auth.createUserWithEmailAndPassword(email, senha).await()
                if (authResult.user != null) {
                    val uid = authResult.user!!.uid
                    val admin = Usuario(email, "Admin", senha, true)
                    usuariosRef.document(uid).set(admin).await()
                    login(email, senha)
                }
            }
        } catch (e: Exception) {
            // Ignora erros aqui (como senha fraca na criação inicial)
        }
    }

    // --- MÉTODOS DE RESERVA ---

    private fun mapSnapshotToList(snapshot: QuerySnapshot): List<Reserva> {
        return snapshot.documents.mapNotNull { doc ->
            doc.toObject(Reserva::class.java)?.apply {
                id = doc.id
            }
        }
    }

    suspend fun getReservasPendentes(): List<Reserva> {
        return try {
            val snapshot = reservasRef
                .whereEqualTo("status", "pendente")
                .get()
                .await()
            mapSnapshotToList(snapshot)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    // --- MELHORIA 3: LIMPEZA DE DATAS PASSADAS ---
    suspend fun getReservasParaCalendario(): List<Reserva> {
        return try {
            // Pega a data de hoje formatada (yyyy-MM-dd)
            val hoje = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

            // Busca no Firebase apenas reservas de hoje em diante
            val snapshot = reservasRef
                .whereGreaterThanOrEqualTo("data", hoje)
                .get()
                .await()

            val todasFuturas = mapSnapshotToList(snapshot)

            // Filtra no código para retornar apenas as que NÃO foram recusadas
            // E ordena por data para mostrar as mais próximas primeiro
            todasFuturas
                .filter { it.status != "recusado" }
                .sortedBy { it.data }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    // --- FIM DA MELHORIA 3 ---

    suspend fun solicitarReserva(area: String, data: String): String {
        val morador = usuarioLogado ?: return "Erro: Usuário não logado."
        if (morador.isAdmin) return "Erro: Admin não pode reservar."

        try {
            // 1. Verificar Duplicatas (Data + Área)
            val snapshotDia = reservasRef
                .whereEqualTo("data", data)
                .whereEqualTo("area", area)
                .get()
                .await()

            val reservasNoDia = mapSnapshotToList(snapshotDia)
            val existeDuplicata = reservasNoDia.any { it.status != "recusado" }

            if (existeDuplicata) {
                return "Erro: Esta data e área já estão reservadas ou pendentes."
            }

            // 2. Verificar Limite (3 por mês)
            val snapshotMorador = reservasRef
                .whereEqualTo("morador.email", morador.email)
                .get()
                .await()

            val minhasReservas = mapSnapshotToList(snapshotMorador)
            val anoMesSolicitado = data.substring(0, 7)
            val contagemMes = minhasReservas.count { reserva ->
                reserva.data.startsWith(anoMesSolicitado) && reserva.status != "recusado"
            }

            val LIMITE_POR_MES = 3
            if (contagemMes >= LIMITE_POR_MES) {
                return "Erro: Você atingiu o limite de $LIMITE_POR_MES reservas neste mês."
            }

            // 3. Salvar
            val novaReserva = Reserva(area = area, data = data, morador = morador)
            reservasRef.add(novaReserva).await()

            return "Sucesso: Solicitação enviada!"

        } catch (e: Exception) {
            e.printStackTrace()
            return "Erro técnico: ${e.message}"
        }
    }

    // --- MÉTODOS DO ADMIN ---
    suspend fun aprovarReserva(id: String) {
        try {
            reservasRef.document(id).update("status", "aprovado").await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun recusarReserva(id: String) {
        try {
            reservasRef.document(id).update("status", "recusado").await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}