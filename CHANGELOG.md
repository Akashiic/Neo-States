# Histórico

Versões de desenvolvimento, uma por fase. Nenhuma foi publicada como release; o registro dos testes de cada uma está
em [docs/TESTES.md](docs/TESTES.md).

## Não lançado (baldes e garrafas como na 26.4.1)

* O balde vazio e a garrafa de vidro acham a água guardada num bloco mesmo quando a mira passa ao lado dele (grade,
  corrente, cerca), e a garrafa enche com essa água.
* A água despejada ao lado do bloco clicado entra num bloco que pode contê-la, em vez de quebrá-lo ou ser recusada. Num
  bloco que já tem água o balde se esvazia sem efeito, e agachado o balde despeja ao lado, como na 26.4.1.
* O ejetor enche e esvazia blocos que contêm água.

## Não lançado (biomas novos do Et Futurum Chrono)

* Os biomas da superfície que o Chrono traz da 26.4.1 (bosque de cerejeiras, jardim pálido, manguezal, oceanos quente,
  morno e frio, entre outros) têm a cor da água e da névoa debaixo d'água da 26.4.1. O Chrono continua opcional: sem
  ele, ou com uma versão sem esses biomas, nada muda.

## Não lançado (blocos de outros mods com água)

* API 5: `registerWaterHolder` deixa outro mod dizer quais blocos dele podem conter água e por quais faces ela não sai
  ([docs/API.md](docs/API.md)).
* Folhas contêm água, as vanilla e as de outros mods, e a guardam só para si: não escorre nem alimenta a água vizinha.
* `World.breakBlock` (`func_147480_a`) deixa a água de um bloco que a contém. Ao quebrar o bloco,
  a água que fica já escorre, sem esperar um vizinho mudar.
* Terra arada fica molhada e cana-de-açúcar fica de pé com a água de um bloco que a contém.
* Pôr ou tirar a água de um bloco (balde, API) avisa os vizinhos: a água que saía dele seca sem esperar outra mudança.
* Uma seção do chunk só ganha o segundo passe de render (sem Angelica) quando algum bloco dela contém água.
* A mudança de água de uma célula deixa de escrever uma linha por bloco no log do cliente (agora em nível debug).

## Não lançado (correção do ícone da água no WDMla)

* O ícone da água volta a sair azul em quem desenha o ícone **fora** do mundo: tooltip do WAILA/WDMla, NEI, prévia de
  item. A textura em cinza só vale agora dentro de `RenderBlocks.renderBlockLiquid`, o único lugar do cliente que
  multiplica o sprite pela cor do bioma. Antes o teste era o passe de render do Forge, que no pack não responde
  "não há passe rodando" na interface: o FalseTweaks reescreve `ForgeHooksClient.getWorldRenderPass` e o Beddium faz o
  meshing fora da thread principal (issue #2: "o ícone da água no WDMla sai cinza").

## 0.1.0-alpha.10 (Fase 10)

* Flecha na água guarda 0,6 do movimento por tick, como no 1.21.1 (era 0,8).
* Build automático no GitHub (`.github/workflows/build.yml`), que publica o jar do mod e o da API.
* Verificado em jogo: mordida e fisgada com o anzol do Kunftig em água dentro de lajes; item levado pela correnteza;
  trilho com água.

## 0.1.0-alpha.9 (Fase 9)

* Itens e orbes de experiência boiam e seguem a correnteza (`physics.floatingItems`). Com isso ligado, a flutuação de
  itens do Et Futurum deixa de valer na água.
* Fora d'água o ar volta 4 por tick, com as bolhas na tela enquanto volta (`physics.modernAirRecovery`).
* Trilhos contêm água; a água corrente não entra mais na célula de um bloco que pode contê-la.

## 0.1.0-alpha.8 (Fase 8)

* A água sai de um bloco que a contém só pelas faces abertas dele (laje, escada, alçapão, escada de mão).
* Correção: o pulo no raso não acontecia para o jogador local.

## 0.1.0-alpha.7 (Fase 7)

* A luz da água dos chunks gerados antes da mudança é refeita uma vez, ao carregar (`physics.relightOldChunks`,
  `physics.relightMillisPerTick`).
* O servidor manda as opções ao cliente, que as segue enquanto conectado.
* Um bloco que contém água, entre duas fontes e sobre bloco sólido ou fonte, enche.
* O fluxo da água hospedada é reagendado quando o chunk carrega.
* API 4 (`isSourceAt`), documentada em [docs/API.md](docs/API.md).

## 0.1.0-alpha.6 (Fase 6)

* Física da água do 1.21.1 (`physics.modernWaterPhysics`): "na água" pela superfície real, empurrão da correnteza,
  afundar a 0,005 por tick, pulo no raso, descer agachado.
* A água tira 1 de luz por bloco (`physics.modernWaterLight`).
* A água hospedada dispara o `BlockFromToEvent` do Bukkit antes de escorrer.
* `state.waterlogging` desliga a camada inteira.

## 0.1.0-alpha.5 (Fase 5)

* A água dentro de blocos é desenhada, com e sem Angelica.

## 0.1.0-alpha.4 (Fase 4)

* Blocos que contêm água: colocar, quebrar, balde, consultas de fluido, espalhamento. API 3. `/neostates autoteste`.

## 0.1.0-alpha.3 (Fase 3)

* A camada de waterlogging: 1 bit por célula, salva no chunk e sincronizada por pacotes próprios; vale abaixo de Y 0
  com o BelowCore. API 2.

## 0.1.0-alpha.2 (Fase 2)

* Textura da água em cinza, cor por bioma e névoa submersa do 1.21.1 (`visual.modernWaterColor`,
  `visual.modernWaterFog`).

## 0.1.0-alpha.1 (Fase 1)

* Esqueleto do mod, API de leitura, `/neostates sonda`.
