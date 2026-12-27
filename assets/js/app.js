"use strict";

const BASE_BIBLIA = "public/biblia/";
const CHAVE_ESTADO = "caminhoComDeus.estado.v1";
const CHAVE_FAVORITOS = "caminhoComDeus.favoritos.v1";

const el = (id) => document.getElementById(id);
const els = {
  versao: el("versao"),
  livro: el("livro"),
  capitulo: el("capitulo"),
  titulo: el("titulo-capitulo"),
  tituloSalmo: el("titulo-salmo"),
  versiculos: el("versiculos"),
  status: el("status"),
  resultados: el("resultados"),
  buscaForm: el("busca-form"),
  busca: el("busca"),
  creditos: el("creditos-texto"),
};

let indice = null;
const cacheLivros = new Map();

const estadoPadrao = { versao: "tr", slug: "genesis", capitulo: 1, tema: "light" };
let estado = { ...estadoPadrao };
try {
  estado = { ...estadoPadrao, ...JSON.parse(localStorage.getItem(CHAVE_ESTADO) || "{}") };
} catch { /* mantém o padrão */ }

function salvarEstado() {
  localStorage.setItem(CHAVE_ESTADO, JSON.stringify(estado));
}

function lerFavoritos() {
  try { return JSON.parse(localStorage.getItem(CHAVE_FAVORITOS) || "[]"); }
  catch { return []; }
}
function salvarFavoritos(favoritos) {
  localStorage.setItem(CHAVE_FAVORITOS, JSON.stringify(favoritos));
}
function chaveFavorito(f) {
  return [f.versao, f.slug, f.capitulo, f.versiculo].join(":");
}

function normalizar(texto) {
  return texto.normalize("NFD").replace(/[\u0300-\u036f]/g, "").toLowerCase();
}

function livroAtual() {
  return indice.livros.find((l) => l.slug === estado.slug) || indice.livros[0];
}

async function carregarLivro(slug, versao = estado.versao) {
  const chave = `${versao}:${slug}`;
  if (cacheLivros.has(chave)) return cacheLivros.get(chave);
  const item = indice.livros.find((l) => l.slug === slug);
  const resposta = await fetch(BASE_BIBLIA + item.arquivos[versao]);
  if (!resposta.ok) throw new Error(`Não foi possível carregar ${item.nome}.`);
  const dados = await resposta.json();
  cacheLivros.set(chave, dados);
  return dados;
}

function preencherCapitulos() {
  const livro = livroAtual();
  els.capitulo.innerHTML = "";
  for (let i = 1; i <= livro.capitulos; i++) {
    const opcao = document.createElement("option");
    opcao.value = String(i);
    opcao.textContent = String(i);
    els.capitulo.append(opcao);
  }
  estado.capitulo = Math.min(Math.max(1, estado.capitulo), livro.capitulos);
  els.capitulo.value = String(estado.capitulo);
}

async function mostrarCapitulo(destacarVersiculo = null) {
  const item = livroAtual();
  estado.slug = item.slug;
  preencherCapitulos();
  els.livro.value = estado.slug;
  els.versao.value = estado.versao;
  salvarEstado();
  els.titulo.textContent = `${item.nome} ${estado.capitulo}`;
  els.versiculos.innerHTML = "<p>Carregando…</p>";

  const dados = await carregarLivro(estado.slug);
  const capitulo = dados.capitulos[estado.capitulo - 1];
  els.tituloSalmo.textContent = capitulo.titulo || "";
  els.versiculos.innerHTML = "";

  const favoritos = new Set(lerFavoritos().map(chaveFavorito));

  for (const versiculo of capitulo.versiculos) {
    const linha = document.createElement("div");
    linha.className = "versiculo";
    linha.id = `v${versiculo.numero}`;
    if (destacarVersiculo === versiculo.numero) linha.classList.add("destacado");

    const numero = document.createElement("span");
    numero.className = "numero";
    numero.textContent = versiculo.numero;

    const bloco = document.createElement("div");
    const texto = document.createElement("p");
    texto.className = "texto";
    texto.textContent = versiculo.texto ||
      "[Sem texto neste versículo na fonte da BLIVRE — veja a nota.]";
    bloco.append(texto);

    for (const nota of versiculo.notas || []) {
      const p = document.createElement("p");
      p.className = "nota";
      p.textContent = `Nota: ${nota}`;
      bloco.append(p);
    }
    for (const referencia of versiculo.referencias || []) {
      const p = document.createElement("p");
      p.className = "referencia";
      p.textContent = `Referência: ${referencia}`;
      bloco.append(p);
    }

    const favorito = {
      versao: estado.versao,
      slug: estado.slug,
      livro: item.nome,
      capitulo: estado.capitulo,
      versiculo: versiculo.numero,
      texto: versiculo.texto,
    };
    const botao = document.createElement("button");
    botao.type = "button";
    botao.className = "favorito" + (favoritos.has(chaveFavorito(favorito)) ? " ativo" : "");
    botao.textContent = favoritos.has(chaveFavorito(favorito)) ? "★" : "☆";
    botao.title = "Favoritar versículo";
    botao.setAttribute("aria-label", `Favoritar ${item.nome} ${estado.capitulo}:${versiculo.numero}`);
    botao.addEventListener("click", () => {
      const lista = lerFavoritos();
      const posicao = lista.findIndex((f) => chaveFavorito(f) === chaveFavorito(favorito));
      if (posicao >= 0) lista.splice(posicao, 1);
      else lista.push(favorito);
      salvarFavoritos(lista);
      mostrarCapitulo(destacarVersiculo);
    });

    linha.append(numero, bloco, botao);
    els.versiculos.append(linha);
  }

  atualizarNavegacao();
  if (destacarVersiculo) {
    document.getElementById(`v${destacarVersiculo}`)?.scrollIntoView({ block: "center" });
  }
}

function posicaoAtual() {
  return indice.livros.findIndex((l) => l.slug === estado.slug);
}

function atualizarNavegacao() {
  const livro = livroAtual();
  const posicao = posicaoAtual();
  const semAnterior = posicao === 0 && estado.capitulo === 1;
  const semProximo = posicao === indice.livros.length - 1 && estado.capitulo === livro.capitulos;
  for (const id of ["anterior", "anterior-final"]) el(id).disabled = semAnterior;
  for (const id of ["proximo", "proximo-final"]) el(id).disabled = semProximo;
}

async function navegar(direcao) {
  const livro = livroAtual();
  const posicao = posicaoAtual();
  if (direcao > 0) {
    if (estado.capitulo < livro.capitulos) estado.capitulo += 1;
    else if (posicao < indice.livros.length - 1) {
      estado.slug = indice.livros[posicao + 1].slug;
      estado.capitulo = 1;
    }
  } else {
    if (estado.capitulo > 1) estado.capitulo -= 1;
    else if (posicao > 0) {
      const anterior = indice.livros[posicao - 1];
      estado.slug = anterior.slug;
      estado.capitulo = anterior.capitulos;
    }
  }
  els.resultados.classList.add("oculto");
  await mostrarCapitulo();
  window.scrollTo({ top: 0, behavior: "smooth" });
}

async function irPara(versao, slug, capitulo, versiculo) {
  estado.versao = versao;
  estado.slug = slug;
  estado.capitulo = capitulo;
  els.resultados.classList.add("oculto");
  await mostrarCapitulo(versiculo);
}

function mostrarResultados(titulo, itens) {
  els.resultados.innerHTML = "";
  const h = document.createElement("h2");
  h.textContent = titulo;
  els.resultados.append(h);
  if (!itens.length) {
    const p = document.createElement("p");
    p.textContent = "Nada encontrado.";
    els.resultados.append(p);
  }
  for (const item of itens) {
    const botao = document.createElement("button");
    botao.type = "button";
    botao.className = "resultado";
    const forte = document.createElement("strong");
    forte.textContent = `${item.livro} ${item.capitulo}:${item.versiculo} `;
    botao.append(forte, document.createTextNode(item.texto));
    botao.addEventListener("click", () => irPara(item.versao, item.slug, item.capitulo, item.versiculo));
    els.resultados.append(botao);
  }
  els.resultados.classList.remove("oculto");
  els.resultados.scrollIntoView({ behavior: "smooth" });
}

async function buscar(termoBruto) {
  const termo = normalizar(termoBruto.trim());
  if (!termo) return;
  const encontrados = [];
  let lidos = 0;
  for (const item of indice.livros) {
    lidos += 1;
    els.status.textContent = `Buscando… livro ${lidos} de ${indice.livros.length}`;
    const dados = await carregarLivro(item.slug);
    for (const capitulo of dados.capitulos) {
      for (const versiculo of capitulo.versiculos) {
        if (normalizar(versiculo.texto).includes(termo)) {
          encontrados.push({
            versao: estado.versao,
            slug: item.slug,
            livro: item.nome,
            capitulo: capitulo.numero,
            versiculo: versiculo.numero,
            texto: versiculo.texto,
          });
          if (encontrados.length >= 100) break;
        }
      }
      if (encontrados.length >= 100) break;
    }
    if (encontrados.length >= 100) break;
  }
  els.status.textContent = encontrados.length >= 100
    ? "Mostrando os primeiros 100 resultados. Refine a busca para ver menos."
    : `${encontrados.length} resultado(s) para “${termoBruto.trim()}”.`;
  mostrarResultados("Resultados da busca", encontrados);
}

async function baixarOffline() {
  if (!("caches" in window)) {
    els.status.textContent = "Este navegador não suporta o download para offline.";
    return;
  }
  const cache = await caches.open("caminho-com-deus-v1");
  const urls = [
    "./", "index.html", "manifest.webmanifest", "assets/css/app.css",
    "assets/js/app.js", "assets/icon.svg", BASE_BIBLIA + "livros.json",
    ...indice.livros.map((l) => BASE_BIBLIA + l.arquivos[estado.versao]),
  ];
  let feitos = 0;
  for (const url of urls) {
    await cache.add(url);
    feitos += 1;
    els.status.textContent = `Baixando para offline… ${feitos} de ${urls.length}`;
  }
  els.status.textContent = "Pronto: esta versão da Bíblia está salva para uso offline neste aparelho.";
}

function aplicarTema() {
  document.documentElement.dataset.theme = estado.tema;
  el("tema").textContent = estado.tema === "dark" ? "☀️" : "🌙";
}

async function iniciar() {
  aplicarTema();
  const resposta = await fetch(BASE_BIBLIA + "livros.json");
  if (!resposta.ok) throw new Error("Não foi possível carregar o índice da Bíblia.");
  indice = await resposta.json();
  els.creditos.textContent = indice.creditos;

  for (const versao of indice.versoes) {
    const opcao = document.createElement("option");
    opcao.value = versao.id;
    opcao.textContent = versao.nome;
    els.versao.append(opcao);
  }

  let grupoAtual = null;
  for (const livro of indice.livros) {
    if (!grupoAtual || grupoAtual.label !== livro.testamento) {
      grupoAtual = document.createElement("optgroup");
      grupoAtual.label = livro.testamento;
      els.livro.append(grupoAtual);
    }
    const opcao = document.createElement("option");
    opcao.value = livro.slug;
    opcao.textContent = livro.nome;
    grupoAtual.append(opcao);
  }

  if (!indice.livros.some((l) => l.slug === estado.slug)) estado.slug = "genesis";
  if (!indice.versoes.some((v) => v.id === estado.versao)) estado.versao = "tr";
  await mostrarCapitulo();
}

els.versao.addEventListener("change", async () => {
  estado.versao = els.versao.value;
  await mostrarCapitulo();
});
els.livro.addEventListener("change", async () => {
  estado.slug = els.livro.value;
  estado.capitulo = 1;
  await mostrarCapitulo();
});
els.capitulo.addEventListener("change", async () => {
  estado.capitulo = Number(els.capitulo.value);
  await mostrarCapitulo();
});
for (const id of ["anterior", "anterior-final"]) {
  el(id).addEventListener("click", () => navegar(-1));
}
for (const id of ["proximo", "proximo-final"]) {
  el(id).addEventListener("click", () => navegar(1));
}
els.buscaForm.addEventListener("submit", (evento) => {
  evento.preventDefault();
  buscar(els.busca.value).catch((erro) => { els.status.textContent = erro.message; });
});
el("mostrar-favoritos").addEventListener("click", () => {
  mostrarResultados("⭐ Versículos favoritos", lerFavoritos());
});
el("baixar-offline").addEventListener("click", () => {
  baixarOffline().catch((erro) => { els.status.textContent = erro.message; });
});
el("tema").addEventListener("click", () => {
  estado.tema = estado.tema === "dark" ? "light" : "dark";
  aplicarTema();
  salvarEstado();
});

if ("serviceWorker" in navigator) {
  navigator.serviceWorker.register("service-worker.js").catch(() => {});
}

iniciar().catch((erro) => {
  els.titulo.textContent = "Não foi possível carregar a Bíblia.";
  els.status.textContent = erro.message;
});
