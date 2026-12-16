# Mitow Lock · Guia de continuidade

**Versão 0.33.1 · Revisão de 16/12/2026**<br />
[Instalação e catálogo](README.md) · [Histórico](CHANGELOG.md) · [Código principal](src/main/java/dev/mitowlock) · [Recursos](src/main/resources/assets/mitowlock)

## Para quem está assumindo

O Mitow Lock é um mod visual para Minecraft Forge, pensado para gravações e cenas inspiradas em Blue Lock Rivals. A equipe trabalha em três frentes.

| Frente | Estado | Próxima ação |
| --- | --- | --- |
| Fluxos equipáveis | 26 fluxos concluídos e aprovados | Preservar o visual e testar regressões em jogadores e atores |
| Cenário | Gol e placar funcionais na mesma aba | Manter colisões, desempenho e sincronização ao ampliar o cenário |
| VFX das habilidades | Morph VFX registrado no BBS FS. Isagi Base · Direct Shot | Validar o efeito com a animação da bola do responsável |

**Ponto de retomada.** O responsável reprovou a semelhança do Direct Shot com o clipe. A 0.33.1 trata somente a falha de edição. Conferir o clique com e sem filme dentro do BBS. Aguardar orientação antes de gastar mais limite no visual. Confira o [guia de uso](README.md#isagi--direct-shot).

## Como reproduzir o ambiente

- Minecraft Java 1.20.1, Forge 47.4.28, JDK 17 de 64 bits, Gradle 8.8 pelo wrapper e ForgeGradle 6.0.54. Os números da versão e o identificador `mitowlock` ficam em [gradle.properties](gradle.properties).
- Clone o repositório privado com uma conta que tenha acesso. Execute os comandos na raiz. Na primeira compilação, o Gradle precisa baixar as dependências.

- Para compilar, coloque o JAR do BBS FS 2.7 para 1.20.1 em `libs/bbs-2.7-1.20.1.jar` ou defina `BBS_FS_JAR` com o caminho absoluto do arquivo. A dependência é `compileOnly`. O JAR distribuído não inclui o BBS e os fluxos e blocos continuam independentes dele.

```powershell
git clone https://github.com/Mitow-OFC/mitowlock.git
Set-Location mitowlock
java -version
.\gradlew.bat build
```

Em Linux ou macOS, use `./gradlew build`. O artefato fica em `build/libs/mitowlock-0.33.1.jar`. Substitua a versão anterior na pasta de mods. O servidor Forge também precisa do mod para usar blocos e itens em rede. O comando `.\gradlew.bat runClient` abre o cliente básico em `run/client`. Para testar as integrações, use uma instância separada com o JAR compilado e os mods abaixo.

| Teste | Ambiente usado |
| --- | --- |
| Cliente de base | Forge com Mitow Lock, sem BBS ou CPM obrigatórios |
| Filmes | [BBS FS 2.7](https://github.com/Wemppy4/bbs-fs), Sinytra Connector 1.0.0-beta.49 e Forgified Fabric API 0.92.6+1.11.15 para 1.20.1 |
| Modelos | [Custom Player Models 0.6.27a](https://github.com/tom5454/CustomPlayerModels) e [cpmbbsaddon 0.4.2](https://github.com/Mitow-OFC/cpmbbsaddon) para o morph CPM no BBS |
| Shaders | Embeddium 0.3.31, Oculus 1.8.0 e Complementary Reimagined r5.9.3 no perfil High |

O [BBS original](https://github.com/mchorse/bbs-mod) serve de referência. A integração foi desenvolvida para a edição FS. Confira as assinaturas da versão instalada se atualizar o BBS. O repositório não inclui os mods externos, as instâncias de teste, os modelos pessoais do CPM ou as gravações brutas.

## O que preservar

### Fluxos e aba criativa

Uma única aba **Mitow Lock** usa o ícone da bola azul e branca. A faixa azul **FLOWS** fica fixa. Os itens são organizados em fileiras pela raridade. A faixa **CENÁRIO** aparece na rolagem após Master, com os dois blocos abaixo dela. Os separadores existem apenas na interface e não devem poluir a busca do Criativo.

| Raridade | Cor da borda | Fluxos |
| --- | --- | --- |
| Rare · 2 | Azul e ciano | Puzzle, Lightning |
| Epic · 4 | Roxo e magenta | Genius, Stealth, Monster, Ice |
| Legendary · 6 | Dourado | Magician Flow, Dribbler, Demon Wings, Wild Card, Crow, Trap |
| Mythic · 4 | Vermelho | Snake, King's Authority, Contrarian, Bee Freestyle |
| World Class · 7 | Prata e branco | Emperor, Demon King, Destructive Impulses, Awakened Genius, Singularity, Ace Eater, Master of All Trades |
| Master · 3 | Arco-íris | Butterfly Dancer, Crown Messenger, Godspeed |

- Os fluxos limitados ficaram fora do catálogo. Master of All Trades pertence a World Class.
- O peitoral é invisível. Cada item tem ícone de fluxo na cor correspondente e nome inglês fixo em versaletes, negrito e gradiente. A borda no slot indica raridade. O contorno fino do personagem acompanha a cor do fluxo.
- O próprio jogador vê a aura em terceira pessoa e no boneco do inventário. A visão local em primeira pessoa fica limpa. O suporte a manequins de armadura foi removido.
- As auras usam arte 2D distribuída em profundidade junto ao corpo. Confira frente, costas e laterais ao girar a câmera. Preserve a oclusão, a legibilidade em ambientes claros e escuros e o desempenho com shaders. Evite partículas vanilla como substituto dos efeitos personalizados.
- No BBS, a trilha `item_chest` registra a troca do fluxo. Ao copiar um ator ou take, preserve essa trilha. O replay usa o tempo local do ator. Para CPM, mantenha o arquivo exportado em `player_models` na máquina de reprodução. Modelos com eixos ou ossos diferentes podem exigir ajustes.

### Gol e placar

| Item | Uso | Espaço livre recomendado, largura × profundidade × altura |
| --- | --- | --- |
| `/give @s mitowlock:stadium_goal` | Clique no centro da linha de gol olhando para o fundo | 19 × 9 × 7 |
| `/give @s mitowlock:scoreboard` | Clique no centro da frente olhando para os suportes | 12 × 7 × 7 |

As duas estruturas têm uma raiz e partes com colisões locais. Ao quebrar uma parte, a estrutura inteira é removida. Preserve a numeração e a ordem das partes ao editar a geometria para não invalidar blocos já colocados.

**Gol.** A boca fica livre. O fundo, os lados e o teto reagem à velocidade perpendicular do impacto. A colisão é a da rede em repouso. A deformação visual não muda a trajetória do ator. O BBS reconstrói os últimos 32 ticks do replay ao mudar de quadro. A otimização reduziu a estrutura de 13.388 para 1.054 faces no mundo e 38 na miniatura. Evite voltar a desenhar cada fio ou usar o modelo completo na mão.

**Placar.** Clique com o botão direito em qualquer parte para editar. Cada lado aceita 0 a 999 e começa em zero. Os botões de ajuste e Zerar alteram a prévia. Salvar ou Enter envia os valores ao servidor. Os dois lados compartilham altura e escala tipográfica. O halo fica no visor do estádio e o editor usa texto simples. O filme mostra o placar salvo no mundo. Mudanças de pontuação não são animadas por uma trilha própria.

## Onde editar

Os caminhos Java abaixo partem de [src/main/java/dev/mitowlock](src/main/java/dev/mitowlock).

| Responsabilidade | Arquivos |
| --- | --- |
| Registros e itens | `MitowLock.java`, `item/FlowAppearance.java`, `item/FlowChestplateItem.java` |
| Seções, bordas e ícones | `client/FlowCreativeSection.java`, `FlowBorder.java`, `FlowItemColors.java` |
| Desenho dos fluxos | `client/FlowAuraRenderer.java`, classes de cada efeito, `FlowSpriteBatch`, `FlowBuffers`, `FlowComposite`, `FlowShaders`, `FlowOutline` |
| BBS e CPM | `client/BbsFlows.java`, `BbsMask.java`, `CpmFlows.java`. A descoberta opcional usa reflexão no cliente |
| Estruturas e rede | `goal/GoalBlock.java`, `GoalGeometry.java`, `GoalEntity.java`, `client/GoalNet.java`, `GoalActors.java`, `GoalRenderer.java` |
| Placar | `score/ScoreEntity.java` para persistência, validação e rede. `client/ScoreScreen.java` e `ScoreRenderer.java` para edição e desenho |

As texturas, malhas, traduções, modelos e shaders ficam em [assets/mitowlock](src/main/resources/assets/mitowlock). As tabelas de saque estão em [data/mitowlock](src/main/resources/data/mitowlock). O Forge carrega os metadados de [mods.toml](src/main/resources/META-INF/mods.toml).

### Editar os modelos de estádio

As malhas compiladas já estão no projeto. Para regenerá-las após alterar os [originais do Blockbench](models), use Node.js 22 ou superior e JDK 17. A geração dos dígitos usa Arial Black. Confira a fonte instalada antes de regenerar a arte.

```powershell
node tools/import-goal.cjs models/Gol_Estadio.bbmodel
node tools/import-score.cjs models/Placar_Estadio.bbmodel
java tools/ScoreGlyphs.java src/main/resources/assets/mitowlock
java tools/DirectShotAtlas.java src/main/resources/assets/mitowlock/textures/vfx/direct_shot.png
```

Os importadores esperam a estrutura específica desses arquivos. Revise as colisões se mudar dimensões. As ferramentas de Godspeed e Crown Messenger ficam em [tools](tools). Para os demais fluxos, os recursos finais versionados são a base disponível.

## Morph VFX · Isagi Base

O objetivo é um **único morph visual no BBS FS**, extensível por efeito. As habilidades são cinematográficas. Não implementar dano, física de chute, regras de futebol ou progressão de estilos. O responsável anima a bola como Model nativo no BBS e controla sua trajetória. O modo Modelo aproveita a matriz que o BBS calcula para cada parte e osso.

Em `client/vfx`, o registro opcional fica em `VfxBootstrap`, o esquema em `VfxForm` e o painel em `VfxEditor`. O identificador é `mitowlock:vfx`. Acrescente estilos e efeitos ao final das listas de `Effects` para preservar os índices gravados. `DirectShot` gera a pose de cada fragmento em função da fase local. `VfxRenderer` resolve o espaço e `VfxClock` usa o controlador já observado por `GoalActors`. A cópia da paleta grava o início. A serialização de um morph já criado preserva o valor. `VfxBatch` acumula os sprites para uma chamada de desenho após o mundo. `ImpactFlash` usa uma cópia da cena só durante o pulso.

### Interface e comportamento

| Controle | Comportamento esperado |
| --- | --- |
| Estilo e VFX | Selecionar o estilo e uma habilidade correspondente. Isagi e NEL Isagi são entradas separadas |
| Modo | Model acompanha as transformações do modelo vinculado. Player acompanha o jogador. World permanece fixo no cenário |
| Variante | Pelo menos duas composições visualmente distintas por efeito. A troca de cor tem controle próprio |
| Transformações | Escala, deslocamento X/Y/Z e rotação X/Y/Z, respeitando as transformações animadas |
| Aparência | Cor, intensidade e transparência independentes |
| Tempo | Loop e duração de cada ciclo. Sem loop, executar uma vez. Ao desativar o morph, terminar o efeito |

O efeito começa no instante em que o morph fica ativo. Calcule a idade a partir da linha do tempo do filme e do início da ativação. Pausar deve congelar a imagem. Voltar, avançar, reiniciar e exportar o mesmo quadro devem produzir o mesmo resultado. Rastros contínuos precisam atravessar os ciclos sem cortes. Uma opção a avaliar é reconstruir o histórico pelo tempo local, como no gol. Os recursos de cada habilidade devem permanecer separados da interface e do controle de tempo comuns.

### Ordem de trabalho acordada

1. Obter avaliação visual de **Isagi Base · Direct Shot** com o chute e a bola animados pelo responsável.
2. Validar o editor, as duas variantes, os três modos, a gravação de propriedades, pausa, busca, reinício, loop e a exportação de um filme. Comparar o mesmo quadro no editor e no vídeo renderizado.
3. Após aprovação, concluir as habilidades comuns dos estilos Base. Só depois passar às versões NEL. Os despertares ficam fora do escopo por enquanto.

A referência `direct_shot.mp4` tem 32,46 s, 2560 × 1440 e cerca de 30 FPS. Solicite o arquivo ao responsável se ele não estiver na máquina. Entre 21,7 e 23 s, a visão lateral mostra a preparação, o flash preto e branco e a expansão ciano. Entre 27,3 e 28,5 s, a visão superior mostra a direção dos fragmentos, as estrelas de quatro pontas e a dissipação. Identifique separadamente a poeira, a bola e a interface. O HUD não faz parte do VFX. O flash é opcional e usa dois estados de alto contraste.

Há quatro gravações iniciais a 30 FPS. As próximas podem ser gravadas a 60 FPS. Prefira clipes por habilidade com repetições e vários ângulos. Para estilos sem gravação, pesquisar showcases atuais, conferir a versão Base ou NEL e evitar referências desatualizadas da wiki. Não incluir gravações brutas nem vídeos de terceiros neste repositório.

## Checklist de regressão e entrega

- [ ] Compilar com o wrapper e verificar o carregamento sem integrações opcionais.
- [ ] Conferir a rolagem da aba única, a última raridade e os dois blocos de cenário. Testar equipar e retirar um fluxo e comparar terceira pessoa, inventário e câmera local.
- [ ] Testar com BBS FS, jogador padrão, humanoide, CPM e morph CPM. Gravar a troca de peitoral e voltar ao quadro anterior. Comparar com e sem shaders.
- [ ] Colocar e remover as estruturas nas quatro direções. Testar obstáculos, impactos fracos e fortes nos dois lados da rede, teto e cantos. Pausar e rebobinar o replay de um ator.
- [ ] Editar dois placares independentes. Conferir 0 - 0, 2 - 13, 999 - 999, cancelamento, persistência ao reabrir o mundo e atualização em outro cliente.
- [ ] Ao concluir uma versão, atualizar o aviso no README, registrar a entrega em CHANGELOG e revisar este guia. Conferir o commit remoto e entregar o JAR correto.

**O que já foi verificado.** Na 0.33.0, o BBS gravou Original e Espiral em um filme de teste com replay do efeito ao lado de um ator CPM, com shaders. A trilha Ativo foi testada com desligamento, reativação e busca. Os testes em [CHANGELOG.md](CHANGELOG.md) distinguem a gravação do mundo da exportação pelo painel do editor.

Na 0.32.0, houve testes locais de 470 contatos e de dimensões para um milhão de combinações de valores. No jogo, foram conferidos 0 - 0 e 2 - 13 com shaders, a edição pela lateral, a gravação dos valores pelo servidor integrado e a repetição de um impacto de ator CPM ao voltar ao mesmo quadro. Os testes numéricos usaram ferramentas locais de desenvolvimento e não rodam automaticamente no Gradle. A matriz completa acima é uma lista de regressão. Servidor dedicado, outros pacotes de shaders e a exportação pelo painel do editor de filmes continuam exigindo testes próprios.
