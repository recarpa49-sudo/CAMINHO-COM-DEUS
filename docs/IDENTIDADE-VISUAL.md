# Identidade visual (arte do diretor, 2026-12-28)

Arte enviada pelo diretor: ícone do app (caminho branco/dourado entre colinas
azuis até a cruz dourada) e folha com 23 ícones azul-marinho/dourado.

## Ícone do app
- Adaptive icon: `res/mipmap-anydpi-v26/ic_launcher.xml` e
  `ic_launcher_round.xml`, foreground `res/drawable-nodpi/ic_launcher_foreground.png`
  (432×432, arte em 384×384 centrada = zona segura), fundo
  `@color/ic_launcher_background` = `#0E2240` (amostrado da arte).
- Legados: `res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png` e
  `ic_launcher_round.png` (48/72/96/144/192 px).
- Play Store: `docs/icone-play-store-512.png` (512×512).
- O ícone provisório `res/drawable/ic_launcher.xml` não é mais referenciado
  pelo manifesto (mantido no repositório; apagar só com autorização).

## Ícones internos (23)
Recortados da folha sem os rótulos, fundo transparente, 256×256, em
`res/drawable-nodpi/`: inicio, biblia, oracoes, estudos_biblicos, quiz,
desafios, louvores, dicionario_biblico, personagens_biblicos, anotacoes,
calendario, favoritos, busca, configuracoes, perfil, notificacoes, voltar,
avancar, compartilhar, tema_claro, tema_escuro, evangelica, catolica
(prefixo `ic_`).

Tema escuro: cada ícone tem versão `_claro` (azul-marinho vira branco, dourado
mantido), ex. `ic_biblia_claro.png`. `AppDrawableIcon`/`AppDrawableIconBadge`
(em `ui/components/AppIcon.kt`) escolhem a versão automaticamente pela
luminância do fundo do tema. Detalhes brancos internos viram transparentes.

## Onde foram aplicados
- Home: Bíblia, Orações, Quiz, Livros (Estudos Bíblicos), Doações (Favoritos —
  escolhido por representar o gesto de doar; Desafios ficou para desafios),
  botão Configurações.
- Welcome e Configurações: Evangélica/Católica; Configurações: Tema Claro/
  Escuro (Sistema usa Configurações).
- Voltar (cabeçalho de todas as telas): ícone Voltar.
- Orações (categorias/itens): Orações. Livros (capítulos): Estudos Bíblicos.
- Não há bottom bar no app atualmente; ícones de funções futuras (Desafios,
  Louvores, Dicionário, Personagens, Anotações, Calendário, Busca, Perfil,
  Notificações, Início, Avançar, Compartilhar) estão prontos para uso.
