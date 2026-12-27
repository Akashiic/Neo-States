# Flattening: block states de verdade na 1.7.10

**Estado**: ideia registrada em 27/12/2026. Nada disto foi implementado nem planejado em fases. É o lembrete do mapa do
projeto, para retomar quando o trabalho começar. O que não foi conferido em código está como **[A VERIFICAR]**.

## Objetivo

O nome do Neo States já diz o que ele deve ser. A água nova foi a primeira parte; a proposta completa é trazer o
flattening da 1.13 para a 1.7.10, fiel ao canônico:

* blocos identificados por **nome** (`minecraft:oak_stairs`, `etfuturum:barrier`), sem ID numérico como identidade;
* **block state** real, com propriedades nomeadas, no lugar do metadata;
* o Neo States como a solução definitiva que substitui o **EndlessIDs** no pack.

## Decidido pelo dono

1. Trocar **tudo** por block state. O metadata deixa de ser a verdade.
2. Os mods antigos, que falam em número e metadata, conversam com um **transformer/adapter** que só simula o formato
   velho para eles.
3. Mods que não passam pelo adapter recebem **hook** próprio.
4. O mod é parte do **núcleo** do jogo, não um acessório. Fidelidade total ao canônico, sem gambiarra.

## Desenho

```
mod novo   ─────────────────────────►  BlockState (a verdade)  ◄──►  paleta por seção  ◄──►  disco / rede
mod antigo ──► adapter (ID e meta de mentira) ──►  BlockState
mod que lê o array cru ──► hook próprio ──► adapter
```

| Peça | Papel |
|---|---|
| Registro por nome | a identidade do bloco é o nome; o número só existe em memória |
| `BlockState` e propriedades | valor imutável por combinação de propriedades, como no moderno |
| Paleta por seção | cada seção do chunk guarda a lista dos seus states e índices para ela |
| Adapter | state → ID e metadata quando o mod lê; ID e metadata → state quando ele escreve |
| Hooks | Mixin (UniMixins), ou ASM onde o Mixin não alcança |
| Conversor de mundo | leva os mundos atuais para o formato novo, no papel do DataFixer da 1.13 |

## O que o repositório já sabe e pesa aqui

* No TEOF o EndlessIDs já guarda metadata de **16 bits**. O limite de 16 valores não é mais de armazenamento, é de
  **semântica**: cada bloco é dono do próprio metadata e o reescreve inteiro
  ([ADR-0001](adr/ADR-0001-armazenamento-waterlogging.md)).
* O ADR-0001 **rejeitou** mexer nos arrays da `ExtendedBlockStorage` (abordagem C) para o waterlogging, por conflito com
  EndlessIDs, ChunkAPI, BelowCore e Angelica. O flattening precisa justamente disso: esta decisão terá de ser reaberta
  num ADR novo.
* O BelowCore guarda as seções de Y < 0 fora de `Chunk.storageArrays` e as salva pelo ChunkAPI. A paleta tem de valer
  para elas também ([COMPATIBILIDADE.md](COMPATIBILIDADE.md)).
* O waterlogging de hoje (1 bit por célula) passaria a ser a propriedade `waterlogged` do state, como no moderno. O
  conversor precisa levar essa camada junto.

## Riscos

| Risco | Observação |
|---|---|
| Perder ou corromper mundo | o conversor só roda em cópia, com volta possível, até estar provado |
| Mods que leem o array do chunk direto | o adapter não os vê. Suspeitos citados: FastCraft, OptiFine, GregTech **[A VERIFICAR]** quais do pack fazem isso |
| Combinações de metadata sem state conhecido | mods antigos usam o metadata como querem; falta uma regra de queda que não perca o valor |
| Itens | na 1.13 o dano dos itens também mudou; decidir se entra no escopo |
| Bukkit no Crucible | plugins usam ID e `byte` de dados; precisam do adapter também **[A VERIFICAR]** |
| Rede | cliente, servidor, Velocity e ProtocolObelisk leem o formato do chunk |
| Desempenho | adapter e paleta ficam no caminho de `getBlock` |

## Em aberto

* Por onde começar. Sugestão da conversa, ainda sem decisão: pelo conversor de mundo.
* Mapear quais mods do pack acessam o array do chunk direto (oferecido, adiado pelo dono).
* Conviver com o EndlessIDs numa transição ou trocar de uma vez.
* Se a base é o formato da 1.13 ou o da 1.21.1, que os outros documentos usam como referência.
