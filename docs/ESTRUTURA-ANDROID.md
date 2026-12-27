# Estrutura Android — CAMINHO COM DEUS

Responsabilidade do Muse: estrutura, códigos-base, integração visual e
compilação do APK. Lógica das funcionalidades, integrações e navegação
complementar: ChatGPT. Revisão do funcionamento: equipe/coordenação.

## Configuração

- Namespace e applicationId: `com.caminhocomdeus`
- minSdk 24, compileSdk/targetSdk 35
- Kotlin 2.0.21 com o plugin `org.jetbrains.kotlin.plugin.compose`
- Android Gradle Plugin 8.7.3, Gradle 8.9, JDK 17
- Compose BOM 2024.09.03; dependências: Compose UI, Material 3,
  Material Icons Core, Activity Compose e Navigation Compose 2.8.2
- Fontes estáticas em `app/src/main/res/font/`: Lora e Inter
  (Regular, Medium, SemiBold), do Google Fonts, licença OFL.
  Para baixar/conferir: `bash tools/baixar-fontes.sh`

## Organização

- `app/src/main/java/com/caminhocomdeus/ui/theme/` — cores, tipografia,
  formas, dimensões e tema Material 3 (identidade visual aprovada;
  não alterar sem aprovação do diretor)
- `app/src/main/java/com/caminhocomdeus/ui/components/` — componentes-base
  reutilizáveis (botão, cartão, campo de texto, cabeçalho, tela etc.)
- `app/src/main/java/com/caminhocomdeus/ui/home/`, `bible/`, `prayers/`,
  `quiz/`, `settings/`, `welcome/` — telas-base recebidas da equipe
- `public/biblia/` — dados da Bíblia Livre (BLIVRE) em JSON, TR e N4,
  com créditos e licença registrados no README; a integração desses
  dados às telas pertence à etapa de funcionalidades

- `app/src/main/java/com/caminhocomdeus/MainActivity.kt` — activity
  principal e navegação entre as telas (welcome → home → bible, prayers,
  quiz, settings), preparadas pelo ChatGPT e integradas pelo Muse;
  tema (claro/escuro/sistema) e experiência guardados em memória de tela

## Pendências de integração (não duplicar)

- Lógica das funcionalidades (dados, estado, integrações): ChatGPT.
  As telas recebem listas vazias nesta etapa; nenhum conteúdo bíblico,
  oração ou pergunta de quiz foi inventado.
- Compilação do APK: somente após as partes estarem integradas e
  revisadas. O workflow `.github/workflows/android.yml` é manual
  (`workflow_dispatch`) justamente para não compilar antes da hora.

## Créditos de terceiros

- Bíblia Livre (BLIVRE), © Diego Santos, Mario Sérgio e Marco Teles,
  licença Creative Commons Atribuição 3.0 Brasil.
- Fontes Lora e Inter, via Google Fonts, licença SIL Open Font License.
