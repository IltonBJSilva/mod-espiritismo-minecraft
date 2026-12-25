# Fontes do plano espiritual

Atualizado em 25/12/2026. Orientação do autor do mod: tudo o que o jogo mostra do plano espiritual tem como base
*Nosso Lar* e as demais obras publicadas pela FEB sobre o tema, principalmente as de André Luiz psicografadas por Chico
Xavier.

## Regras

1. **Ordem das fontes:** Kardec dá os princípios. As obras de André Luiz dão os lugares, a organização e a rotina. O
   filme de 2010 serve só como referência visual.
2. Todo elemento novo do plano espiritual indica obra e capítulo. Sem fonte, é marcado como "adaptação do jogo".
3. As obras são protegidas (ver `fontes_e_licencas.md`). O jogo usa **resumo próprio com referência**, nunca o texto do
   livro. O PDF serve só para consulta e não entra no repositório nem no `.jar`.
4. Só vai para o jogo o que foi conferido no texto da obra.

## Texto consultado

*Nosso Lar*, edição em português com ficha da FEB:
https://www.oconsolador.com.br/linkfixo/bibliotecavirtual/chicoxavier/nossolar.pdf

Em 25/12/2026 foram lidos por inteiro este livro e os outros 12 da coleção. As anotações estão em `leituras_andre_luiz/` e
o plano, em `PLANO_A_VIDA_NO_MUNDO_ESPIRITUAL.md`.

## O que o livro diz e o que muda no mod

| Tema | No livro (resumo) | Situação no mod | O que fazer |
|---|---|---|---|
| Muralha | Há altos muros com trepadeiras floridas e uma grande porta (cap. 3). A muralha tem um sistema magnético de defesa (cap. 9) | O código e a documentação diziam que o livro não a descreve | **Não pôr a placa "adaptação do filme" na muralha.** Corrigir os comentários de `LayoutColonia` e `PecasMuralha`; pôr trepadeiras floridas |
| Desenho da muralha | O livro não dá formato, número de portões nem torres na muralha | 4 portões, 12 torres, planta circular | Manter e indicar como adaptação |
| Governadoria | Palácio com torres altíssimas, no centro de uma praça ajardinada; dela partem os seis Ministérios, em forma triangular (cap. 8) | Já representado, com cúpula e farol | Manter; cúpula e farol são adaptação |
| Repuxos | Fontes de água colorida na praça (cap. 9) | 4 fontes na praça | Dar cor às fontes |
| Torres brancas | Torres alvas e retas, lembrando lírios, com aves coloridas pousadas (cap. 7) | Não conferido | Acrescentar torres e aves (papagaios) |
| Prece coletiva | Ao entardecer, toda a cidade ora com o Governador; os 72 Ministros o acompanham (caps. 3 e 8); surge um coração azul com estrias douradas e caem flores azuis que se desfazem ao toque (cap. 3) | Há prece do entardecer na agenda | Acrescentar música, coração azul e pétalas azuis em partículas |
| Alimentação | Caldo e água fresca na chegada (cap. 3). Regeneração e Auxílio têm mais alimento; nos demais, só o indispensável (cap. 9). Também há frutas, sucos e concentrados (cap. 18) | O caldo é citado na agenda | Variar o alimento por Ministério |
| Água | A União Divina magnetiza o Rio Azul; o Auxílio prepara água como alimento e remédio (cap. 10) | Lago, rio e reservatório existem | Permitir recolher água no reservatório |
| Curso do rio | Passa pelo Bosque (a nascente não é citada), abastece a cidade, reúne-se abaixo da Regeneração e deixa a colônia no ponto oposto ao Bosque (cap. 10) | Canal circular que deságua no lago | Indicar o canal como adaptação |
| Aeróbus | Carro muito comprido, a uns cinco metros do chão, com antenas na capota; paradas a cada três quilômetros (cap. 10) | Carro parado sobre as estações | Conferir comprimento e antenas |
| Música no trabalho | As oficinas tocam música, que chega às ruas (cap. 11) | Não conferido | Música ambiente perto das oficinas |
| Salões verdes | Salas de aula entre árvores, criadas por Veneranda; no Esclarecimento, uma em forma de estrela para cinco turmas; há outros na Regeneração e no Bosque (cap. 32) | Não encontrado no traçado | Construir o salão em estrela no Esclarecimento |
| Campo da Música | Chega-se por uma praça da Elevação e a entrada é paga; coreto na entrada, música popular nas pontas e música elevada no centro; fontes luminosas (cap. 45) | Anfiteatro com concha acústica | Acrescentar coreto e fontes luminosas |
| Volitação | Quem já tem essa faculdade evita usá-la nas vias públicas, por respeito aos demais; é usada longe da cidade (cap. 50) | Não existe | Liberar só fora da cidade e com adiantamento |

## Bônus-hora como mecânica (caps. 21 e 22)

- É uma ficha de serviço com valor de compra, não uma moeda. Comida e roupa básicas são de todos, mesmo de quem ainda não trabalha.
- Uma hora de serviço vale um bônus, seja qual for o cargo. Serviço de sacrifício vale o dobro ou o triplo.
- O dia pede pelo menos 8 horas de serviço, com até 4 extras: no máximo 72 por semana, sem contar os sacrificiais.
- Um lar custa 30 mil bônus, e cada família pode ter só um. No jogo o valor precisa ser reduzido.
- Pode ser gasto em favor de amigos, e quanto mais serviço, mais se pode interceder por alguém.
- O saldo não passa por herança; o lar, sim.
- Cada Ministério tem o seu registro. A contagem de serviço vale mais do que o saldo.

**No jogo:** guardar separados o saldo e o total de horas servidas. O total nunca diminui. Nada essencial é cobrado.

## Outras obras

A coleção já foi lida: ver `PLANO_A_VIDA_NO_MUNDO_ESPIRITUAL.md`.

*Memórias de um Suicida* (Yvonne A. Pereira, FEB) continua como base do Vale dos Suicidas, com os cuidados descritos em
`UMBRAL_2_0_FONTES_E_FIDELIDADE.md`.
