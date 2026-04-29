# 🏢 App Android - Reservas de Condomínio

Aplicativo Android desenvolvido em Kotlin para cadastro e gerenciamento de reservas de condomínio, com integração ao Firebase.

## 📱 Funcionalidades

- Cadastro e controle de reservas
- Tela para morador
- Tela para administrador
- Listagem de reservas
- Atualização de dados integrada ao Firebase

## 🚀 Tecnologias utilizadas

- Kotlin
- Android Studio
- Jetpack Compose
- Firebase
- Gradle

## 🔥 Objetivo do projeto

Projeto acadêmico desenvolvido para praticar desenvolvimento mobile, persistência em nuvem e organização de regras de negócio em um aplicativo Android.

## 📂 Estrutura

```text
app/
  src/
    main/
      java/com/appcondominio/
        MainActivity.kt
        GerenciadorDados.kt
        Reserva.kt
        Usuario.kt
```

## ⚠️ Observação sobre Firebase

O arquivo `google-services.json` não foi incluído no repositório por segurança.  
Para executar o projeto, é necessário configurar um projeto Firebase próprio e adicionar o arquivo em:

```text
app/google-services.json
```

## ▶️ Como executar

1. Abrir o projeto no Android Studio
2. Configurar o Firebase e adicionar o `google-services.json`
3. Sincronizar o Gradle
4. Executar em emulador ou dispositivo Android
