# ✝️ CAMINHO COM DEUS

Uma plataforma cristã para fortalecer a fé, aprender a Palavra e crescer espiritualmente.

## 📖 Sobre o projeto

O CAMINHO COM DEUS é um aplicativo cristão para Android que reunirá ferramentas de leitura bíblica, oração, aprendizado, conhecimento e desenvolvimento espiritual.

Nosso objetivo é criar uma plataforma moderna, completa, acessível e fácil de utilizar.

## 🚀 Funcionalidades planejadas

- 📖 Bíblia completa.
- 🙏 Central de orações.
- 🧠 Quiz cristão.
- 📅 Versículo do dia.
- 📚 Planos de leitura.
- ✍️ Estudos bíblicos.
- ⭐ Desafios diários.
- 🎵 Área de louvores.
- 📕 Dicionário bíblico.
- 👥 Personagens bíblicos.
- 📝 Anotações pessoais.
- 🗓️ Calendário cristão.
- 🤖 Assistente bíblico com inteligência artificial.
- ❤️ Favoritos e marcações.

## 🎨 Identidade visual

- Aplicativo Android.
- Interface moderna e intuitiva.
- Tema claro e tema escuro.
- Opção para alternar entre os temas.
- Design adaptável a diferentes telas.
- Desempenho otimizado para celulares modestos.

## 🤖 Equipe de desenvolvimento

| Integrante | Responsabilidade |
|---|---|
| ChatGPT | Coordenação, programação e integração |
| Muse | Operação do GitHub e organização dos arquivos |
| Claude | Desenvolvimento e revisão |
| Gemini | Desenvolvimento, pesquisa e integrações |
| DeepSeek | Programação e arquitetura |
| Grok | Desenvolvimento, testes e avaliação |

Todas as IAs poderão contribuir com programação, análise e melhorias.

## 🛠️ Desenvolvimento

O projeto será desenvolvido por etapas:

1. Fundação e identidade visual.
2. Navegação e configurações.
3. Bíblia e leitura.
4. Orações e diário espiritual.
5. Quiz e aprendizado.
6. Estudos e conteúdos cristãos.
7. Recursos inteligentes.
8. Testes, otimização e versão Android.

## 📌 Situação atual

Em desenvolvimento — Etapa 1: Fundação do aplicativo.

A tecnologia definitiva e a estrutura de arquivos serão documentadas após a definição técnica do projeto.

## ❤️ Nossa missão

Criar uma plataforma que ajude pessoas a conhecer melhor a Bíblia, fortalecer sua fé e manter uma rotina de aprendizado e oração.

**CAMINHO COM DEUS — Fé, conhecimento e propósito.**

## 📖 Leitor bíblico (BLIVRE)

O repositório já contém um leitor bíblico web leve, sem framework, pensado para celulares modestos e para ser reaproveitado na futura versão Android:

- 66 livros, nas versões **BLIVRE TR** (Textus Receptus) e **BLIVRE N4** (Nestle 1904);
- seleção de livro e capítulo, versículos numerados e navegação entre capítulos;
- busca por palavras e expressões, sem diferenciar acentos;
- favoritos de versículos salvos no aparelho;
- tema claro e escuro;
- funcionamento offline após baixar a versão escolhida no próprio leitor.

Os textos ficam em JSON, um arquivo por livro:

```text
public/biblia/
  livros.json
  tr/genesis.json
  tr/mateus.json
  n4/genesis.json
  n4/mateus.json
```

Para abrir localmente, sirva a pasta do projeto com um servidor estático (por exemplo, `python3 -m http.server`) e acesse `index.html`. Abrir o arquivo diretamente pode bloquear a leitura dos JSON pelo navegador.

### Fonte, licença e créditos

Não há JSON oficial no repositório da Bíblia Livre; os JSON deste projeto foram convertidos dos textos-fonte oficiais em `textos/f4`, sem alterar o conteúdo bíblico. Para regenerar:

```bash
python3 tools/converter-blivre.py /caminho/para/BibliaLivre/textos/f4
```

> Todas as Escrituras em português citadas são da Bíblia Livre (BLIVRE), Copyright © Diego Santos, Mario Sérgio, e Marco Teles, http://sites.google.com/site/biblialivre/ — versão 2025.1.0 (janeiro de 2025). Licença Creative Commons Atribuição 3.0 Brasil (http://creativecommons.org/licenses/by/3.0/br/). Reprodução permitida desde que devidamente mencionados fonte e autores.
