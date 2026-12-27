#!/usr/bin/env python3
"""Converte os textos-fonte oficiais da Bíblia Livre (formato f4) para JSON.

Uso:
    python3 tools/converter-blivre.py /caminho/para/BibliaLivre/textos/f4

O script apenas lê os arquivos de texto da BLIVRE; ele não executa nenhum
código do repositório de origem. A saída é gravada em public/biblia/, com um
JSON por livro para cada versão (TR e N4), além do índice livros.json.

Fonte: https://github.com/blivre/BibliaLivre (versão 2025.1.0)
Licença do texto bíblico: Creative Commons Atribuição 3.0 Brasil.
"""

from __future__ import annotations

import json
import re
import sys
from pathlib import Path

# Ordem canônica dos 66 livros: (arquivo-fonte, slug usado no JSON)
LIVROS = [
    ("gen", "genesis"), ("exod", "exodo"), ("lev", "levitico"),
    ("num", "numeros"), ("deut", "deuteronomio"), ("jos", "josue"),
    ("juiz", "juizes"), ("rute", "rute"), ("1sa", "1-samuel"),
    ("2sa", "2-samuel"), ("1rs", "1-reis"), ("2rs", "2-reis"),
    ("1crn", "1-cronicas"), ("2crn", "2-cronicas"), ("esd", "esdras"),
    ("nee", "neemias"), ("est", "ester"), ("jo", "jo"),
    ("sal", "salmos"), ("prov", "proverbios"), ("ecl", "eclesiastes"),
    ("cant", "cantares"), ("isa", "isaias"), ("jer", "jeremias"),
    ("lam", "lamentacoes"), ("eze", "ezequiel"), ("dan", "daniel"),
    ("ose", "oseias"), ("joel", "joel"), ("amos", "amos"),
    ("oba", "obadias"), ("jon", "jonas"), ("miq", "miqueias"),
    ("naum", "naum"), ("hab", "habacuque"), ("sof", "sofonias"),
    ("ageu", "ageu"), ("zac", "zacarias"), ("mal", "malaquias"),
    ("mat", "mateus"), ("mar", "marcos"), ("luc", "lucas"),
    ("joao", "joao"), ("atos", "atos"), ("rom", "romanos"),
    ("1cor", "1-corintios"), ("2cor", "2-corintios"), ("gal", "galatas"),
    ("efes", "efesios"), ("fil", "filipenses"), ("col", "colossenses"),
    ("1tes", "1-tessalonicenses"), ("2tes", "2-tessalonicenses"),
    ("1tim", "1-timoteo"), ("2tim", "2-timoteo"), ("tito", "tito"),
    ("flm", "filemom"), ("heb", "hebreus"), ("tiag", "tiago"),
    ("1ped", "1-pedro"), ("2ped", "2-pedro"), ("1joao", "1-joao"),
    ("2joao", "2-joao"), ("3joao", "3-joao"), ("jud", "judas"),
    ("apo", "apocalipse"),
]

VERSOES = {
    "tr": "BLIVRE TR (Textus Receptus)",
    "n4": "BLIVRE N4 (Nestle 1904)",
}

CREDITOS = (
    "Todas as Escrituras em português citadas são da Bíblia Livre (BLIVRE), "
    "Copyright © Diego Santos, Mario Sérgio, e Marco Teles, "
    "http://sites.google.com/site/biblialivre/ — versão 2025.1.0 "
    "(janeiro de 2025). Licença Creative Commons Atribuição 3.0 Brasil "
    "(http://creativecommons.org/licenses/by/3.0/br/). Reprodução permitida "
    "desde que devidamente mencionados fonte e autores."
)

MARCADOR = re.compile(r"^\\(\*?[a-zA-Z][a-zA-Z0-9-]*)(.*)$", re.DOTALL)


def limpar(texto: str) -> str:
    texto = " ".join(texto.split())
    texto = re.sub(r"\s+([,.;:!?%”’\)\]])", r"\1", texto)
    texto = re.sub(r"([“‘\(\[])\s+", r"\1", texto)
    return texto.strip()


def aplicar_correcoes(slug: str, versao: str, lista_capitulos: list[dict]) -> None:
    """Aplica correções documentadas, sem inventar texto bíblico.

    1. Na fonte f4 da BLIVRE (TR e N4) falta o marcador de Marcos 5:19: o
       texto do versículo 19 vem incorporado ao 18. Aqui ele é separado no
       início de "Porém Jesus não lhe permitiu", restaurando a numeração.
    2. Na fonte f4 da BLIVRE TR falta o texto de Atos 28:29 (só há a nota).
       O texto é suprido da edição BLIVRE de 2018, da mesma tradução, com
       nota explicativa no versículo, até a fonte atual ser corrigida.
    """
    if slug == "atos" and versao.startswith("BLIVRE TR"):
        for capitulo in lista_capitulos:
            if capitulo["numero"] != 28:
                continue
            for versiculo in capitulo["versiculos"]:
                if versiculo["numero"] == 29 and not versiculo["texto"]:
                    versiculo["texto"] = (
                        "E havendo ele dito isto, os judeus foram embora, "
                        "havendo entre eles grande discussão."
                    )
                    versiculo.setdefault("notas", []).append(
                        "Texto suprido da edição BLIVRE de 2018: na fonte "
                        "atual (2025.1.0) este versículo está sem texto na TR."
                    )
        return
    if slug != "marcos":
        return
    for capitulo in lista_capitulos:
        if capitulo["numero"] != 5:
            continue
        versiculos = capitulo["versiculos"]
        if any(v["numero"] == 19 for v in versiculos):
            return
        for indice, versiculo in enumerate(versiculos):
            if versiculo["numero"] != 18:
                continue
            inicio = versiculo["texto"].find("Porém Jesus não lhe permitiu")
            if inicio <= 0:
                return
            texto_19 = versiculo["texto"][inicio:].strip()
            versiculo["texto"] = versiculo["texto"][:inicio].strip()
            versiculos.insert(indice + 1, {"numero": 19, "texto": texto_19})
            return


def converter_livro(caminho: Path, slug: str, testamento: str, versao: str) -> dict:
    linhas = caminho.read_text(encoding="utf-8-sig").splitlines()
    meta: dict[str, str] = {}
    capitulos: dict[int, dict] = {}
    versiculo_atual: dict | None = None
    titulo_pendente: str | None = None
    modo: str | None = None  # meta | nota | referencia | titulo
    buffer: list[str] = []
    chave_meta: str | None = None

    def fechar_buffer() -> None:
        nonlocal modo, buffer, titulo_pendente, chave_meta
        texto = limpar(" ".join(buffer))
        if modo == "meta" and chave_meta:
            meta[chave_meta] = texto
        elif modo == "nota" and versiculo_atual is not None and texto:
            versiculo_atual.setdefault("notas", []).append(texto)
        elif modo == "referencia" and versiculo_atual is not None and texto:
            versiculo_atual.setdefault("referencias", []).append(texto)
        elif modo == "titulo" and texto:
            titulo_pendente = texto
        modo = None
        buffer = []
        chave_meta = None

    for linha in linhas:
        linha = linha.rstrip("\n")
        marcador = MARCADOR.match(linha.strip()) if linha.strip().startswith("\\") else None

        if marcador:
            nome, resto = marcador.group(1), marcador.group(2).strip()
            if nome == "v":
                if modo:
                    fechar_buffer()
                referencia = resto.split()[0] if resto else ""
                partes = referencia.rsplit(".", 2)
                capitulo_num = int(partes[-2])
                versiculo_num = int(partes[-1])
                capitulo = capitulos.setdefault(
                    capitulo_num,
                    {"numero": capitulo_num, "titulo": titulo_pendente, "versiculos": []},
                )
                if capitulo["titulo"] is None and titulo_pendente:
                    capitulo["titulo"] = titulo_pendente
                titulo_pendente = None
                versiculo_atual = {"numero": versiculo_num, "texto": ""}
                capitulo["versiculos"].append(versiculo_atual)
                continue
            if nome in ("name-long", "name-short", "abbreviation", "ubs-code"):
                if modo:
                    fechar_buffer()
                modo, chave_meta, buffer = "meta", nome, [resto] if resto else []
                continue
            if nome in ("*name-long", "*name-short", "*abbreviation", "*ubs-code"):
                fechar_buffer()
                continue
            if nome == "fn":
                if modo:
                    fechar_buffer()
                modo, buffer = "nota", [resto] if resto else []
                continue
            if nome == "*fn":
                fechar_buffer()
                if resto and versiculo_atual is not None:
                    versiculo_atual["texto"] += " " + resto
                continue
            if nome == "ref":
                if modo:
                    fechar_buffer()
                modo, buffer = "referencia", [resto] if resto else []
                continue
            if nome == "*ref":
                fechar_buffer()
                if resto and versiculo_atual is not None:
                    versiculo_atual["texto"] += " " + resto
                continue
            if nome == "psalm-title":
                if modo:
                    fechar_buffer()
                modo, buffer = "titulo", [resto] if resto else []
                continue
            if nome == "*psalm-title":
                fechar_buffer()
                continue
            if nome in ("added", "*added", "key", "*key"):
                # Palavras acrescentadas e termos-chave fazem parte do texto.
                if resto:
                    if modo:
                        buffer.append(resto)
                    elif versiculo_atual is not None:
                        versiculo_atual["texto"] += " " + resto
                continue
            # Marcador desconhecido: preserva o restante como texto.
            if resto:
                if modo:
                    buffer.append(resto)
                elif versiculo_atual is not None:
                    versiculo_atual["texto"] += " " + resto
            continue

        if modo:
            buffer.append(linha)
        elif versiculo_atual is not None:
            versiculo_atual["texto"] += " " + linha

    if modo:
        fechar_buffer()

    lista_capitulos = [capitulos[n] for n in sorted(capitulos)]
    for capitulo in lista_capitulos:
        if capitulo["titulo"] is None:
            del capitulo["titulo"]
        for versiculo in capitulo["versiculos"]:
            versiculo["texto"] = limpar(versiculo["texto"])

    aplicar_correcoes(slug, versao, lista_capitulos)

    return {
        "livro": meta.get("name-short", slug),
        "nomeLongo": meta.get("name-long", meta.get("name-short", slug)),
        "abreviacao": meta.get("abbreviation", ""),
        "codigo": meta.get("ubs-code", ""),
        "slug": slug,
        "testamento": testamento,
        "versao": versao,
        "capitulos": lista_capitulos,
    }


def main() -> int:
    if len(sys.argv) != 2:
        print(__doc__)
        return 2
    origem = Path(sys.argv[1])
    destino = Path(__file__).resolve().parent.parent / "public" / "biblia"
    indice_livros = []

    for posicao, (fonte, slug) in enumerate(LIVROS):
        testamento = "Antigo Testamento" if posicao < 39 else "Novo Testamento"
        arquivos = {}
        dados_referencia = None
        for versao_id, versao_nome in VERSOES.items():
            caminho = origem / versao_id / f"{fonte}.txt"
            if not caminho.exists():
                print(f"Arquivo-fonte não encontrado: {caminho}", file=sys.stderr)
                return 1
            dados = converter_livro(caminho, slug, testamento, versao_nome)
            pasta = destino / versao_id
            pasta.mkdir(parents=True, exist_ok=True)
            (pasta / f"{slug}.json").write_text(
                json.dumps(dados, ensure_ascii=False, separators=(",", ":")) + "\n",
                encoding="utf-8",
            )
            arquivos[versao_id] = f"{versao_id}/{slug}.json"
            dados_referencia = dados
        assert dados_referencia is not None
        indice_livros.append({
            "slug": slug,
            "nome": dados_referencia["livro"],
            "nomeLongo": dados_referencia["nomeLongo"],
            "abreviacao": dados_referencia["abreviacao"],
            "codigo": dados_referencia["codigo"],
            "testamento": testamento,
            "capitulos": len(dados_referencia["capitulos"]),
            "arquivos": arquivos,
        })

    indice = {
        "fonte": "Bíblia Livre (BLIVRE)",
        "repositorioFonte": "https://github.com/blivre/BibliaLivre",
        "versaoFonte": "2025.1.0 (janeiro de 2025)",
        "licenca": "Creative Commons Atribuição 3.0 Brasil (CC BY 3.0 BR)",
        "creditos": CREDITOS,
        "versoes": [
            {"id": "tr", "nome": VERSOES["tr"]},
            {"id": "n4", "nome": VERSOES["n4"]},
        ],
        "livros": indice_livros,
    }
    destino.mkdir(parents=True, exist_ok=True)
    (destino / "livros.json").write_text(
        json.dumps(indice, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
    )
    print(f"Convertidos {len(indice_livros)} livros x {len(VERSOES)} versões para {destino}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
