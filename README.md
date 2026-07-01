# EcoPonto Mobile

Aplicativo Android nativo em Kotlin com Jetpack Compose, migrado do projeto EcoPonto para atender a Entrega 3.2 e manter os principais fluxos do app original.

## Como executar

1. Abra o projeto no Android Studio.
2. Use JDK 17 ou o JDK embutido do Android Studio.
3. Aguarde a sincronizacao do Gradle.
4. Selecione um emulador ou dispositivo Android.
5. Execute o modulo `app` pelo botao **Run**.

## Telas e fluxos migrados

- Tela inicial com escolha entre cliente e empresa.
- Login e cadastro de cliente.
- Login e cadastro de empresa/cooperativa.
- Area do cliente com busca de pontos de coleta.
- Filtros por nome, material, cidade e UF.
- Detalhes do ponto de coleta.
- Favoritos locais por usuario.
- Tela de localizacao com permissao em tempo de execucao.
- Area da empresa com perfil editavel.
- Lista de pontos da empresa.
- Criacao, edicao e exclusao de pontos de coleta.
- Selecao de imagem pela galeria usando Photo Picker.

## Chamada de API

O aplicativo consome a API real do EcoPonto:

```text
https://ecoponto-api-08ow.onrender.com/
```

Endpoints principais usados:

```text
POST /auth/login/usuario
POST /auth/registro/usuario
POST /auth/login/cooperativa
POST /auth/registro/cooperativa
GET  /pontos-coleta
GET  /pontos-coleta/{id}
GET  /pontos-coleta/meus/lista
POST /pontos-coleta
PUT  /pontos-coleta/{id}
DELETE /pontos-coleta/{id}
GET  /cooperativas/perfil
PUT  /cooperativas/perfil
```

As chamadas sao feitas com Retrofit, Coroutines e OkHttp. O token retornado no login e salvo localmente e enviado no header:

```text
Authorization: Bearer <token>
```

## Recursos nativos

Recursos Android implementados:

- **Galeria de fotos:** `ActivityResultContracts.PickVisualMedia`, usada no cadastro/edicao de pontos e em uma tela de demonstracao.
- **Localizacao:** permissao `ACCESS_FINE_LOCATION`/`ACCESS_COARSE_LOCATION` em tempo de execucao e leitura de ultima localizacao conhecida via `LocationManager`.
- **Armazenamento local:** `SharedPreferences` para sessao e favoritos.

## Dependencias principais

- Jetpack Compose
- Retrofit
- Gson Converter
- OkHttp Logging Interceptor
- Lifecycle ViewModel Compose
- Coil Compose

## Gerar APK Release

Pelo Android Studio:

1. Abra **Build**.
2. Selecione **Generate Signed Bundle / APK**.
3. Escolha **APK**.
4. Crie ou selecione uma chave de assinatura.
5. Selecione o build type **release**.
6. Finalize o assistente para gerar o APK assinado.

Via terminal, se o Gradle ou Gradle Wrapper estiver configurado:

```bash
./gradlew assembleRelease
```

Neste workspace nao ha `gradlew` versionado. Caso o Android Studio crie o wrapper, use o comando acima; caso contrario, gere o APK pelo Android Studio.
