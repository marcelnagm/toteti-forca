# Toteti Forca

Jogo de forca Android nativo, feito em Kotlin e Jetpack Compose — sem Expo. A proposta é usar o celular como apoio ao jogo físico: a tela mostra a palavra secreta, registra as letras já tentadas e acompanha os erros, enquanto as pessoas continuam usando as peças do brinquedo.

## Recursos

- Cadastro do nome do jogador antes de iniciar.
- Rodadas configuráveis de 1 a 50 palavras.
- Filtro opcional para palavras que começam com, terminam com ou contêm uma ou mais letras selecionadas.
- Banco local com 520 palavras: 20 palavras para cada letra de A a Z. Letras raras incluem empréstimos e termos de uso corrente.
- Teclado visual de A a Z, com letras acertadas e erradas identificadas.
- Acentos são tratados como a letra-base durante o palpite, mas preservados na apresentação da palavra.
- Resumo final com vitórias, derrotas e porcentagem de palavras ganhas.
- Placar local persistente com as dez melhores porcentagens; desempate por vitórias, quantidade de palavras e registro mais recente.
- Animações de revelação das letras, peças do teclado e resultado da palavra.
- Splash screen Android nativa e ícone original do mascote Toteti.
- Paleta inspirada no brinquedo: base vermelha e peças verdes/amarelas.

## Abrir e compilar

Abra a pasta no Android Studio (Giraffe ou mais recente), aguarde a sincronização do Gradle e execute a configuração `app` em um dispositivo ou emulador Android. O projeto usa `minSdk 24` e `compileSdk 35`.

Para compilar pelo terminal com Android SDK configurado:

```bash
./gradlew test
./gradlew assembleDebug
```

## Regras

Cada palavra é sorteada sem repetição dentro da rodada. A pessoa tem seis erros permitidos por palavra. Espaços e hífens são revelados automaticamente. A taxa de acerto é `vitórias ÷ total de palavras da rodada × 100`.
