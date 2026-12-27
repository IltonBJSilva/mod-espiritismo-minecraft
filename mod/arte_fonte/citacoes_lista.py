"""
Lista as referências a obras (e os textos entre aspas) que aparecem nos textos do mod.

Uso, a partir de qualquer pasta (lê só mod/src/main e os documentos do jogador, não grava nada no projeto):
    python -X utf8 mod/arte_fonte/citacoes_lista.py                  resumo por arquivo
    python -X utf8 mod/arte_fonte/citacoes_lista.py --lista          uma linha por texto: arquivo:linha, tipo, texto
    python -X utf8 mod/arte_fonte/citacoes_lista.py --refs           uma linha por referência com capítulo ou questão
    python -X utf8 mod/arte_fonte/citacoes_lista.py --lista --so biblioteca

Tipos: R = tem capítulo, questão ou item; A = tem trecho entre aspas; O = só cita uma obra ou um autor.
Comentários de código ficam de fora: o jogador não os lê.
"""
import json
import re
import sys
from pathlib import Path

RAIZ = Path(__file__).resolve().parents[2]
FONTES = [RAIZ / "mod/src/main/java", RAIZ / "mod/src/main/resources/assets", RAIZ / "mod/src/main/resources/data"]
DOCS = ["README.md", "CHANGELOG.md", "docs/GUIA_DO_JOGADOR.md", "docs/BIBLIOTECA_E_CONTEUDO.md",
        "docs/NARRATIVA_E_ITENS.md", "docs/MANSAO_DO_CAMINHO.md", "docs/MEDIUNIDADE_E_PERCEPCAO.md",
        "docs/JORNADAS_E_MODELOS_3D.md", "docs/COMO_TESTAR_NO_MINECRAFT.md", "docs/COMANDOS.md",
        "docs/O_QUE_ENTROU_E_O_QUE_FALTA.md", "docs/fontes_e_licencas.md"]

NUM = r"(?:\d+|[IVXLC]+\b)"
REF = re.compile(
    r"\b(?:LE|LM|ESE|EV)\b[^.;\n]{0,12}\d|\bq\.\s*\d|\bquest(?:ão|ões)\s+\d|\bcaps?\.\s*" + NUM
    + r"|\bcap[ií]tulos?\s+" + NUM + r"|\bit(?:em|ens)\s+\d|\b(?:Mateus|Marcos|Lucas|João|Mt|Mc|Lc|Jo)\s+\d+[:,.]\s*\d"
    + r"|\bnº\s*\d+")
OBRA = re.compile(
    r"Livro dos Esp[ií]ritos|Livro dos M[ée]diuns|Evangelho segundo|Céu e o Inferno|\bA G[êe]nese\b|O que é o Espiritismo"
    r"|Obras [Pp]óstumas|Revista Esp[ií]rita|Viagem [Ee]sp[ií]rita|[Mm]ais simples expressão|Os Mensageiros"
    r"|Missionários da Luz|Obreiros da Vida|No Mundo Maior|Libertação|Entre a Terra e o Céu|Domínios da Mediunidade"
    r"|Ação e Reação|Evolução em Dois|Mecanismos da Mediunidade|Sexo e Destino|E a Vida Continua|Parnaso|Paulo e Estêvão"
    r"|Há Dois Mil Anos|Memórias de um Suicida|André Luiz|Emmanuel|Joanna de|Kardec|Chico Xavier|Divaldo|Léon Denis"
    r"|Yvonne|Bezerra|Eurípedes|livro Nosso Lar|Nosso Lar, cap|Gabriel Delanne|Camille Flammarion|Meimei|Scheilla")
ASPAS = re.compile(r"“[^”]{12,}”|\"[^\"]{12,}\"|«[^»]{12,}»")


def textos_java(fonte):
    """Devolve (linha, texto) de cada texto do código, unindo os que são somados com +."""
    saida, i, linha, n = [], 0, 1, len(fonte)
    junta = False
    while i < n:
        c = fonte[i]
        if c == "\n":
            linha += 1
            i += 1
        elif fonte.startswith("//", i):
            i = fonte.find("\n", i)
            i = n if i < 0 else i
        elif fonte.startswith("/*", i):
            f = fonte.find("*/", i)
            f = n if f < 0 else f + 2
            linha += fonte.count("\n", i, f)
            i = f
        elif c == "'":
            i += 4 if fonte[i + 1] == "\\" else 3
        elif c == '"':
            ini = linha
            if fonte.startswith('"""', i):
                f = fonte.index('"""', i + 3)
                t = fonte[i + 3:f]
                linha += t.count("\n")
                i = f + 3
            else:
                f = i + 1
                while fonte[f] != '"':
                    f += 2 if fonte[f] == "\\" else 1
                t = fonte[i + 1:f]
                i = f + 1
            t = t.replace("\\n", "\n").replace('\\"', '"').replace("\\t", " ")
            if junta and saida:
                saida[-1] = (saida[-1][0], saida[-1][1] + t)
            else:
                saida.append((ini, t))
            junta = False
        else:
            if c == "+" and fonte[max(0, i - 200):i].rstrip().endswith('"'):
                junta = True
            elif not c.isspace():
                junta = False
            i += 1
    return saida


def textos_json(fonte):
    saida = []

    def anda(v):
        if isinstance(v, dict):
            for x in v.values():
                anda(x)
        elif isinstance(v, list):
            for x in v:
                anda(x)
        elif isinstance(v, str):
            p = fonte.find(json.dumps(v, ensure_ascii=False)[1:-1])
            saida.append((fonte.count("\n", 0, max(p, 0)) + 1, v))
    anda(json.loads(fonte))
    return saida


def tipo(t):
    return ("R" if REF.search(t) else "") + ("A" if ASPAS.search(t) else "") + ("O" if OBRA.search(t) else "")


def todos():
    arquivos = []
    for pasta in FONTES:
        for a in sorted(pasta.rglob("*")):
            s = a.as_posix()
            if a.suffix == ".java" and "/teste/" not in s and "/Testes" not in s:
                arquivos.append(a)
            elif a.suffix == ".json" and ("/lang/" in s or "/data/" in s):
                arquivos.append(a)
    arquivos += [RAIZ / d for d in DOCS if (RAIZ / d).exists()]
    for a in arquivos:
        fonte = a.read_text(encoding="utf-8", errors="replace")
        if a.suffix == ".java":
            ts = textos_java(fonte)
        elif a.suffix == ".json":
            try:
                ts = textos_json(fonte)
            except ValueError:
                continue
        else:
            ts = list(enumerate(fonte.split("\n"), 1))
        yield a.relative_to(RAIZ).as_posix(), ts


def main():
    args = sys.argv[1:]
    so = args[args.index("--so") + 1] if "--so" in args else ""
    soma = {"R": 0, "A": 0, "O": 0}
    for nome, ts in todos():
        if so not in nome:
            continue
        curto = nome.split("/espiritismo/", 1)[-1]
        conta = {"R": 0, "A": 0, "O": 0}
        for i, (linha, t) in enumerate(ts):
            k = tipo(t)
            if not k:
                continue
            for x in k:
                conta[x] += 1
                soma[x] += 1
            um = re.sub(r"\s+", " ", t).strip()
            if "--lista" in args:
                # Referência sozinha num campo: mostra também o texto anterior, que é o que ela sustenta.
                if "R" in k and len(um) < 90 and nome.endswith(".java") and i:
                    um = "[" + re.sub(r"\s+", " ", ts[i - 1][1]).strip()[-300:] + "] " + um
                print(f"{curto}:{linha}\t{k}\t{um}")
            elif "--refs" in args and "R" in k:
                for m in REF.finditer(um):
                    print(f"{curto}:{linha}\t{um[max(0, m.start() - 60):m.end() + 40]}")
        if not {"--lista", "--refs"} & set(args) and any(conta.values()):
            print(f"{conta['R']:4} {conta['A']:4} {conta['O']:4}  {curto}")
    print(f"Textos com capítulo, questão ou item: {soma['R']}; com aspas: {soma['A']}; com obra ou autor: {soma['O']}",
          file=sys.stderr)


if __name__ == "__main__":
    main()
