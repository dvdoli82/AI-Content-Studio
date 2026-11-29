# 🌈 Alfababy 2.0

App Android (Kotlin + Jetpack Compose) para crianças aprenderem o alfabeto em português, com voz (TTS pt-BR).
Versão melhorada do Alfababy 1.0, agora com **calendário**.

## O que há de novo

| | 1.0 | 2.0 |
|---|---|---|
| Calendário | — | 📅 Mês com dias da semana falados, "Hoje é sábado, 29 de novembro", dias marcados com ⭐/📖, sequência 🔥 de dias seguidos e **letra do dia** que abre a lição |
| Progresso | estrelas somem ao fechar | ⭐ estrelas, letras aprendidas ✅ e histórico diário **salvos no aparelho** |
| Aprender | letra + palavra | maiúscula **e** minúscula, emoji da palavra, vogais destacadas, deslizar para trocar, barra de progresso, botão "ouvir palavra" |
| Jogo | 1 modo, 3 opções | 2 modos (**Onde está a letra?** e **Com que letra começa?**), níveis Fácil/Médio/Difícil (3/4/6 opções), não repete a letra, animação de acerto, tremidinha no erro, vibração, sequência de acertos |
| Voz | fala rápida; falha silenciosa sem pt-BR | mais lenta e amigável para crianças; aviso + botão para instalar a voz pt-BR; para de falar ao sair do app |
| Navegação | botão voltar fechava o app | voltar retorna ao início; transições animadas |
| Pais | — | 👨‍👩‍👧 Área dos pais: resumo, letras que faltam, ligar/desligar voz, apagar progresso |
| Visual | tema roxo padrão do Android Studio, cores dinâmicas | paleta infantil fixa, ícone próprio |

Nenhum dado sai do aparelho; não pede nenhuma permissão.

## Compilar

Requer JDK 17+ e Android SDK (plataforma 35).

```bash
cd alfababy
./gradlew testDebugUnitTest   # testes do calendário, jogo e progresso
./gradlew assembleDebug       # APK em app/build/outputs/apk/debug/app-debug.apk
```

Ou abra a pasta `alfababy/` no Android Studio e clique em ▶ Run.

## Estrutura

```
app/src/main/java/com/example/alfababy/
  MainActivity.kt          voz (TextToSpeech pt-BR)
  data/Alphabet.kt         letras, palavras e emojis
  data/PtCalendar.kt       textos do calendário em pt-BR, grade do mês, letra do dia
  data/ProgressStore.kt    estrelas, letras aprendidas, histórico por dia, sequência
  data/GameLogic.kt        rodadas do jogo
  ui/AlfababyApp.kt        navegação
  ui/screens/              Início, Aprender, Todas as letras, Jogo, Calendário, Área dos pais
```
