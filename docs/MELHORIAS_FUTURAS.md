# Mod Espiritismo — Melhorias Futuras

Atualizado em 22/11/2026. Este documento reúne tudo o que ainda falta no mod: o que deixa o jogo mais fiel à doutrina
e às obras, o que o deixa mais bonito, as pendências para fechar a próxima versão, os problemas técnicos conhecidos e o
conteúdo planejado. Para cada item há uma estimativa de tempo e o jeito de fazer, no MCreator ou no código.

## Sumário

0. [Próxima sessão: tarefas rápidas](#próxima-sessão-tarefas-rápidas)
1. [Ordem recomendada](#ordem-recomendada)
2. [Mais fiel à doutrina e às obras](#mais-fiel-à-doutrina-e-às-obras)
3. [Mais bonito](#mais-bonito)
4. [Para fechar a próxima versão](#para-fechar-a-próxima-versão)
5. [Problemas técnicos conhecidos](#problemas-técnicos-conhecidos)
6. [Outros conteúdos planejados](#outros-conteúdos-planejados)
7. [Estimativa de tempo](#estimativa-de-tempo)
8. [Como fazer: MCreator ou código à mão](#como-fazer-mcreator-ou-código-à-mão)

---

## Próxima sessão: tarefas rápidas

Combinado em 22/11/2026 para fazer na próxima sessão. Total de cerca de 2 a 3 horas.

- [ ] **Corrigir a informação sobre a muralha** de Nosso Lar: ela está no livro (caps. 3 e 9), então a placa "adaptação
      do filme" foi cancelada. Ver `FONTES_PLANO_ESPIRITUAL.md`.
- [ ] **Revisar citações** LE q. 132 e 642 em `Ensinamentos.java` e `Glossario.java`: tirar as aspas e usar paráfrase
      com referência (~1 h).
- [ ] **Atualizar o README**: 117 testes, 37 conquistas, citar mediunidade, cidades, Mansão e Vale (~30 min).
- [ ] **Copiar para o repositório, fazer o commit e dar push**: correção da Amélie, `GUIA_DO_JOGADOR`,
      `MELHORIAS_FUTURAS` e os 8 commits parados (~20 min). Rodar os testes automáticos antes. Commit só no nome do
      autor, sem coautor.
- [ ] **Publicar a release v1.1.0** com o `.jar` (~30 min).

Depois: passe com recolhimento (algumas horas, precisa de teste no jogo).

---

## Ordem recomendada

1. **Testar e ajustar no jogo** o que já existe.
2. **Fazer as skins** dos personagens históricos.
3. **Fazer a reunião mediúnica.**
4. **Revisar as citações.**

Juntos, esses quatro levam cerca de 1 semana e são os que mais melhoram o mod. As citações e a correção sobre a muralha levam
menos de meio dia e podem ser feitos a qualquer momento.

---

## Mais fiel à doutrina e às obras

### 1. Reunião mediúnica de verdade

É a prática central de *O Livro dos Médiuns*, e hoje a mesa mediúnica é só decoração. Falta uma reunião completa:

- dirigente e médiuns em volta da mesa;
- prece de abertura;
- comunicação de um Espírito sofredor;
- esclarecimento pelo diálogo;
- prece de encerramento.

A psicografia ainda está pela metade e a psicofonia não existe.

### 2. Passe e água fluidificada com mais contexto

Hoje são quase um clique. Ficaria mais fiel com uma prece antes, um momento de recolhimento e o lembrete de que são
apoio, não cura.

### 3. Detalhes do livro *Nosso Lar* que faltam

- O **bônus-hora** como mecânica de trabalho (hoje é só uma placa).
- A **alimentação** da colônia (água e caldos).
- A **prece coletiva** com a Governadoria.
- A **volitação** dos Espíritos mais elevados, longe das vias públicas.

### 4. Separar livro e filme

A muralha está no livro (caps. 3 e 9). O formato circular, os quatro portões e as doze torres são adaptação. Ver
`FONTES_PLANO_ESPIRITUAL.md`.

### 5. Revisar as citações antigas

A auditoria apontou trechos entre aspas nos Ensinamentos (LE q. 132 e 642). Eles precisam ser conferidos no livro ou
virar paráfrase com a referência.

### 6. Umbral completo

Só o Vale dos Suicidas (região-piloto) existe. Faltam as outras regiões já pesquisadas, baseadas em *Nosso Lar*,
*Memórias de um Suicida* e *Ação e Reação*:

- Ruínas do Costume, Bosque dos Ecos e Encruzilhada dos Rumores (já declaradas no código, mas desligadas);
- os interiores do Psiquiátrico e do Isolamento;
- a Cidade Universitária;
- a Mansão Paz.

As Trevas ficam só como menção educativa, de propósito.

---

## Mais bonito

### 1. Testar e ajustar no jogo

É o mais urgente. Nosso Lar monumental, as cidades, a Mansão do Caminho e o Vale foram gerados por código e nunca
foram conferidos com os olhos. Telhados, fachadas e proporções quase sempre precisam de ajuste. Pontos a conferir:

- **Cidades:** fachadas, telhados das casas giradas, pontes, placas e coreto.
- **Mansão do Caminho:** placas, livro do atril, orientação das camas, pérgola e quadra.
- **Nosso Lar:** os 106 edifícios do traçado monumental.
- **Umbral:** o Vale dos Suicidas e a Colônia de Recuperação.

### 2. Skins próprias

Os voluntários da Mansão e os moradores das cidades são aldeões comuns. Kardec, Amélie, Chico Xavier, Divaldo Franco
e Haroldo Dutra merecem skins feitas à mão; as atuais foram geradas por script.

### 3. Texturas feitas à mão

Itens e blocos são pixel-art de 16×16 gerada por Python. Um artista ou um pacote de texturas melhora muito.

### 4. Luz e partículas no plano espiritual

- **Nosso Lar:** luz suave, brilho nas pessoas mais elevadas, flores, água correndo.
- **Umbral:** neblina com profundidade.

### 5. Som e música

Música ambiente própria para Nosso Lar (ou peças de domínio público, como já foi feito com a *Ode à Alegria*), sinos,
vozes distantes e o vento do Umbral.

### 6. Telas com identidade visual

O Diário, a Biblioteca e o Mapa usam telas simples. Ficariam melhores com fundo de papel, moldura e ícones próprios.

---

## Para fechar a próxima versão

- [ ] Copiar a correção da Amélie (oficial descarregada) do workspace para o repositório e fazer o commit.
- [ ] Dar push dos 8 commits locais (Fases 5 e 6) e publicar a release com o `.jar` (v1.1.0 e depois v2.0).
- [ ] Atualizar o README: ele ainda diz 66 testes (hoje são 117) e 29 conquistas (hoje são 37), e não cita a
      mediunidade, as cidades, a Mansão nem o Vale.
- [ ] Testar no jogo as áreas novas (lista em "Mais bonito", item 1).
- [ ] Testar com 2 jogadores: percepção mediúnica individual, campanha de doações, agenda em grupo, mutirão da Mansão e
      sinal de socorro.

---

## Problemas técnicos conhecidos

| Problema | Efeito para o jogador |
| --- | --- |
| O aeróbus e a retirada da área de obra do Centro ainda não usam o teleporte seguro | Risco pequeno de chegar num lugar ruim |
| Cidades só são geradas em terreno pouco acidentado | Mundos montanhosos têm menos cidades |
| Estruturas de outros mods podem se sobrepor (a única proteção é o espaçamento grande) | Possível conflito em packs de mods |
| Os voluntários da Mansão são aldeões comuns, sem skin própria | Visual genérico |
| O servidor de testes automáticos não carrega Nosso Lar e o Umbral | Parte da lógica dessas dimensões só é testada indiretamente |

---

## Outros conteúdos planejados

| Área | O que falta |
| --- | --- |
| Mediunidade | Psicofonia e reuniões mediúnicas sérias; psicografia com textos conforme o contexto |
| Cidades | Cidade grande rara, cidade histórica, rotas de transporte e estações entre cidades |
| Biblioteca | Texto integral em português (depende de fonte em domínio público comprovada); volumes da *Revista Espírita*; a busca da tela só procura nas obras |
| Ideias do roteiro | Família espiritual, mundos da escala espírita visitáveis, minimapa |

---

## Estimativa de tempo

Estimativas por sessões de trabalho com o Claude, no mesmo ritmo das fases anteriores (vários agentes ao mesmo tempo).

### Fidelidade

| Item | Tempo | Observação |
| --- | --- | --- |
| Reunião mediúnica | 1–2 dias | O maior desta parte: fluxo novo, falas, psicografia e psicofonia, testes |
| Passe e água com contexto | algumas horas | Ajuste no que já existe |
| Detalhes de *Nosso Lar* | 1–2 dias | O bônus-hora como mecânica é o que pesa; a volitação é mais visual |
| Corrigir a informação sobre a muralha | minutos | |
| Revisar citações | 1–2 horas | Conferir as fontes e passar para paráfrase com referência |
| Umbral completo | 4–7 dias | Cada região nova dá mais ou menos o trabalho que o Vale deu |

**Subtotal: cerca de 1,5 a 2 semanas.**

### Beleza

| Item | Tempo | Observação |
| --- | --- | --- |
| Testar e ajustar no jogo | 3–5 dias de ciclos | Depende do autor: ele joga e manda prints, o Claude corrige |
| Skins | 1 dia por script, ou semanas com artista | Feita à mão de verdade pede um artista ou o editor de skin |
| Texturas | 1–2 dias por script, ou semanas com artista | Mesma situação das skins |
| Luz e partículas | 1–2 dias | Sem shader (exigiria outro mod); com partículas, luz e blocos dá para chegar longe |
| Som e música | 1 dia para integrar | Precisa dos arquivos de áudio: gravações de domínio público (ex.: Musopen) ou feitas por alguém |
| Telas com identidade visual | 1–2 dias | |

**Subtotal: cerca de 1,5 a 2 semanas, mais o tempo dos testes no jogo e da arte feita à mão.**

### Total

- **Tudo o que o Claude consegue fazer sozinho:** cerca de 3 a 4 semanas de sessões.
- **Com arte feita à mão por um artista:** algumas semanas a mais, em paralelo.

---

## Como fazer: MCreator ou código à mão

**Regra geral:**

- **MCreator:** bom para coisas simples (item, bloco, textura, som, ação de clique com mensagem).
- **Código à mão (Java):** necessário para os sistemas complexos. Quase todo o mod hoje é código à mão, no pacote
  `espiritismo/`, e o MCreator não consegue editar essa parte.

### Preparação (uma vez só)

1. **Onde editar:** sempre no workspace real, `C:\Users\ilton\MCreatorWorkspaces\mod_espiritismo_minecraft`. A pasta
   `E:\Repositorio\mod-espiritismo-minecraft\mod` é só uma cópia para o git.
2. **Editor de código:** instale o **IntelliJ IDEA Community** (gratuito) e abra a pasta do workspace como projeto
   Gradle. Ele dá autocompletar e mostra os erros na hora.
3. **Testar:**
   - no MCreator, o botão **Run Client**;
   - para rodar os testes automáticos: `./gradlew -I testes/gametest.init.gradle runGameTestServer --offline`.
4. **Cuidados importantes:**
   - Feche o MCreator antes de editar arquivos à mão. Se ele estiver aberto, guarda a versão antiga e sobrescreve.
   - O **Build** do MCreator recria algumas texturas, e os scripts em `arte_fonte/` também geram texturas. Se você
     desenhar uma textura à mão, **não rode mais o script** daquela textura, senão ela é apagada.
   - Estruturas (cidades, casas, Nosso Lar) só mudam em **mundo novo** ou em terreno ainda não gerado.

### Fidelidade

| Tarefa | Como fazer |
| --- | --- |
| Corrigir a informação sobre a muralha | À mão: ajustar os comentários de `LayoutColonia.java` e `PecasMuralha.java` em `espiritismo/colonia/` |
| Revisar citações | À mão: abra `espiritismo/Ensinamentos.java` e `espiritismo/biblioteca/Glossario.java`, procure os trechos entre aspas (LE q. 132 e 642), confira no livro e reescreva com suas palavras, mantendo "(LE, q. 132)" no fim |
| Passe com recolhimento | No MCreator: uma *Procedure* que, ao clicar no Passista, mostra uma mensagem, espera alguns segundos e mostra outra. À mão: na classe do Passista (pacote `espiritismo/npc`), use um contador de ticks e mande as mensagens em sequência |
| Reunião mediúnica | Só à mão. Copie o modelo das histórias pessoais (`espiritismo/narrativa/`), que já têm etapas, respostas clicáveis no chat e validação no servidor. A reunião vira uma "história" com etapas: prece, comunicação, diálogo de esclarecimento e prece final. Para saber quem vê o Espírito, use `Mediunidade.percebe(...)` |
| Bônus-hora, alimentação, prece coletiva | À mão. Dados novos do jogador são *attachments*, e todo attachment **tem de ser registrado em `Moralidade.java`** (registrar em outra classe trava o jogo). A participação na agenda (`narrativa/Agenda`) já registra trabalho: é só somar horas ali |
| Regiões novas do Umbral | À mão. O Vale serve de modelo: `umbral2/LayoutVale.java` (formato), `umbral2/PlanoVale.java` (o que construir) e o enum `Regiao`, onde as outras regiões já existem com `implementada=false` |

### Beleza

| Tarefa | Ferramenta | Como fazer |
| --- | --- | --- |
| Skins | **Blockbench** (gratuito) ou um editor de skin on-line, 64×64 | Edite os PNGs em `src/main/resources/assets/mod_espiritismo_minecraft/textures/entities/` (ex.: `allankardec.png`, `chicoxavier.png`). Os moradores ficam em `textures/populacao/`. Depois, não rode mais os scripts que geram essas skins |
| Texturas de itens e blocos | **LibreSprite**, **Piskel** ou **Aseprite**, 16×16 | Substitua os PNGs em `textures/item/` e `textures/block/` com o mesmo nome. No MCreator também dá pelo gerenciador de texturas do workspace |
| Modelos 3D (blocos e móveis) | **Blockbench** | Exporte como modelo Java Block/Item e importe no MCreator como modelo do bloco |
| Som e música | **Audacity**, exportando em `.ogg` mono | No MCreator, crie um elemento *Sound* e importe o arquivo (ele cuida do `sounds.json`). Depois toque o som numa Procedure ou no código |
| Partículas e luz | MCreator ou código | No MCreator: Procedure "a cada tick, gerar partícula" num bloco. À mão: partículas no tick do jogador, só em Nosso Lar. Para luz suave, use blocos de luz escondidos nas construções |
| Telas mais bonitas | Editor de imagem + código | Desenhe um fundo PNG (papel, moldura) e, na classe da tela (ex.: `biblioteca/client/TelaBiblioteca`), desenhe a imagem no início do `render` com `guiGraphics.blit(...)`. O editor de GUI do MCreator não edita essas telas, porque elas são feitas à mão |
| Testar e ajustar estruturas | O próprio jogo | Crie um mundo novo, use `/locate structure ...`, tire prints com F2 e veja as coordenadas com F3. Depois ajuste os números em `mundo/Plantas.java`: cada `p.b(x, y, z, bloco)` é um bloco, relativo ao canto da estrutura |

### Divisão sugerida

- **Autor do mod:** arte (skins, texturas, modelos, sons) e testes no jogo.
- **Claude:** sistemas em código (reunião mediúnica, bônus-hora, Umbral, telas).

Assim as duas partes andam ao mesmo tempo.
