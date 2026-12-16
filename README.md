# Mitow Lock

> [!IMPORTANT]
> **Última atualização · 0.33.1 · 16/12/2026**<br />
> Correção de **Iniciar no cursor** sem filme carregado. O visual do Direct Shot está pendente de revisão.
>
> A aba **Mitow Lock** reúne 26 fluxos e a seção **CENÁRIO** com o gol e o placar. O BBS FS 2.7 ganhou o morph **VFX** com **Isagi › Direct Shot** nas variantes Original e Espiral.
>
> **Vai assumir o projeto?** Comece pelo [guia de continuidade](HANDOFF.md). Consulte o [histórico de versões](CHANGELOG.md) para ver alterações, testes e pendências.

Mod de auras e cenários para **Minecraft 1.20.1** com **Forge 47.4.28** e **Java 17**, inspirado nos fluxos de Blue Lock: Rivals.

- **Awakened Genius** tem pulsos de três pontas que sobem dos pés à cabeça, chamas brancas com brilho rosa e blocos de números que surgem em posições diferentes e se desfazem nas bordas.
- **Impulsos Destrutivos** combina ondas ciano que sobem dos pés à cabeça, curvas de tinta preta, névoa azul e respingos luminosos em camadas 2D.
- **Corvo** tem silhuetas pretas e roxas que batem as asas, ganham distância e passam à frente e atrás do jogador. Faíscas violeta e penas luminosas se desprendem da aura.
- **Freestyle da Abelha** tem volutas douradas, fuligem escura e estrelas amarelas de quatro pontas que cintilam em alturas e profundidades diferentes.
- **Raio** tem descargas finas em magenta, pulsos curtos, névoa violeta e pequenos pontos verdes distribuídos em planos 2D ao redor do corpo.
- **Imperador** combina rosas azuis, ramos luminosos e chamas em ciano, azul e magenta.
- **Rei Demônio** tem chamas azuis e ciano que se acumulam acima da cabeça, volutas que se soltam pelas laterais e pontos de luz.
- **Dribbler** tem chamas de núcleo amarelo com bordas laranja e vermelhas, retícula pontilhada e brasas que sobem ao redor do jogador.
- **Snake** tem dois feixes verde-limão que se cruzam no peito, passam pelas laterais do corpo e se cruzam novamente nas costas. O X acompanha a rotação do tronco e mantém o ciclo de quatro segundos. Fitas violetas passam sobre as diagonais. Contornos verdes e pretos aparecem entre as manchas de fumaça roxa ao redor do corpo.
- **Contrarian** combina ondas ciano e brancas junto à silhueta, chamas azuis ascendentes e arcos de luz que se desfazem em pequenos fragmentos amarelos.
- **Demon Wings** combina duas asas de energia rosa e magenta com cortes escuros e faíscas sobre o corpo. A energia sobre a roupa usa um ciclo de 64 quadros amostrado do clipe, aplicado separadamente no tronco, nos braços e nas pernas. As asas acompanham a rotação do tronco e se estendem para trás.
- **Wild Card** faz seis cartas em chamas girarem juntas em torno do jogador. As chamas usam 32 quadros animados em 2D, com brasas e fuligem. Os olhos ficam sem efeitos.
- **Ace Eater** combina plasma violeta, descargas magenta sobre a roupa, manchas lilás e pontos de luz. Os pontos de emissão acompanham o tronco e cada chama é uma animação 2D independente.

- **Singularity** envolve o corpo em chamas azuis e ciano, pontos de luz e caveiras em movimento. Uma meia caveira com um olho luminoso acompanha a cabeça. Use `/give @s mitowlock:singularity_flow`.

- **Puzzle** combina chamas azuis, pontos de luz e peças de quebra-cabeça pretas e ciano que se afastam do corpo. Não há efeito nos olhos. Use `/give @s mitowlock:puzzle_flow`.

- **Monster** concentra chamas amarelas e pretas no braço e na perna direitos. Uma chama curta acompanha a bochecha direita sem cobrir os olhos. Use `/give @s mitowlock:monster_flow`.

- **Stealth** envolve os ombros, os braços e as pernas com chamas verde-neon. Ondas finas e pequenos anéis atravessam a roupa. Use `/give @s mitowlock:stealth_flow`.

- **Ice** combina chamas brancas e ciano, arcos de luz e flocos de seis pontas que giram em grupos. Pequenos brilhos aparecem perto dos pés. Use `/give @s mitowlock:ice_flow`.
- **Genius** envolve o corpo em fumaça magenta com reflexos brancos. Números de 1 a 16 sobem e mudam em sequências independentes. Use `/give @s mitowlock:genius_flow`.

- **Magician Flow** combina uma coluna magenta de centro branco, arcos de luz, pequenos naipes e fragmentos que sobem em volta do jogador. Use `/give @s mitowlock:magician_flow`.

- **Trap** tem chamas ciano que se abrem ao lado dos braços, traços de tinta e redemoinhos negros entre os ombros e junto aos pés. Use `/give @s mitowlock:trap_flow`.

- **King's Authority** combina chamas vermelhas com bordas pretas, descargas brancas nas laterais e raios que cruzam o tronco. Use `/give @s mitowlock:kings_authority_flow`.

- **Butterfly Dancer** envolve o corpo com luz branca e amarela, pontas verde-limão e pequenos brilhos que se desprendem da borda. Use `/give @s mitowlock:butterfly_dancer_flow`.

- **Crown Messenger** combina uma aura verde ascendente e uma crista de fogo dourada com labaredas verdes e alaranjadas, fragmentos escuros e faíscas douradas. Use `/give @s mitowlock:crown_messenger_flow`.
- **Godspeed** combina arcos elétricos ciano, faíscas douradas e rastros que acompanham o deslocamento. Use `/give @s mitowlock:godspeed_flow`.
- **Master of All Trades** combina névoa violeta, chamas lilás e fragmentos luminosos. Use `/give @s mitowlock:master_of_all_trades_flow`.

Os 26 fluxos têm um contorno de um pixel na silhueta do jogador, em terceira pessoa e no inventário. A linha acompanha a pose e usa a cor principal de cada fluxo.

## CENÁRIO

O **sᴛᴀᴅɪᴜᴍ ɢᴏᴀʟ** fica na aba **Mitow Lock**, logo abaixo da faixa **CENÁRIO**, depois dos fluxos Master. O comando é `/give @s mitowlock:stadium_goal`. De frente para o fundo do gol, clique no chão no centro da linha de gol. O travessão fica sobre essa linha e a rede se estende para a frente de quem coloca. Para deixar espaço para os suportes, reserve 19 blocos de largura, 9 de profundidade e 7 de altura. O modelo mantém a escala de 16 unidades por bloco do arquivo Gol_Estadio.bbmodel.

A abertura é livre. As traves, os postes, os tensores e os painéis da rede usam caixas locais. Quebre qualquer parte para remover a estrutura inteira. A colisão usa a forma em repouso. A deformação é visual e reage à velocidade perpendicular ao painel. Não muda o movimento gravado dos atores do BBS. Para reconstruir impactos, a integração consulta as trilhas de posição do replay e a linha do tempo.

A rede usa uma grade texturizada sobre painéis flexíveis. As traves e os cabos mantêm o formato do modelo. As laterais compartilham os pontos de contato com o teto e o fundo. O item na mão, na barra rápida e no inventário usa uma miniatura de 38 faces. O gol no campo usa 1.054 faces.

O **sᴄᴏʀᴇʙᴏᴀʀᴅ** fica ao lado do gol. Use `/give @s mitowlock:scoreboard` ou pegue o item na seção **CENÁRIO**. Clique no chão no centro da frente do painel, olhando na direção dos suportes. Reserve 12 blocos de largura, 7 de altura e 7 de profundidade. Cada placar começa em 0 - 0. Clique com o botão direito no visor ou nos suportes, digite de 0 a 999 por lado ou use os botões de ajuste. Salve com Enter ou **Salvar**. **Zerar** altera a prévia e **Cancelar** descarta as alterações. Os valores ficam no mundo e aparecem nos filmes do BBS. A edição do placar não cria quadros-chave no filme.

O gol usa as superfícies de colisão da rede para calcular os impactos. Nos filmes do BBS FS 2.7, o mod consulta o tempo de cada ator e reconstrói o movimento ao pausar ou mudar de quadro.

Para importar o placar, use `node tools/import-score.cjs caminho/Placar_Estadio.bbmodel` e `java tools/ScoreGlyphs.java src/main/resources/assets/mitowlock` com a fonte Arial Black instalada. Para atualizar o modelo do gol a partir da mesma estrutura de malhas, use Node.js 22 ou superior com `node tools/import-goal.cjs caminho/Gol_Estadio.bbmodel` na pasta do projeto. Alterações nas dimensões exigem revisar as formas de colisão.

## Filmes e morphs do BBS FS 2.7

No Forge 1.20.1, instale o BBS FS 2.7 com Sinytra Connector e Forgified Fabric API para usar a integração. O Mitow Lock também funciona sem o BBS. A integração é automática no cliente e não exige alterar o JAR do BBS.

- Equipe um fluxo no peitoral durante a gravação normal de um ator. O gravador do BBS guarda o item na trilha `item_chest`, inclusive as trocas e a retirada. Ao editar ou copiar um take, preserve essa trilha. Filmes antigos sem o item gravado precisam que ele seja definido no peitoral do ator.
- O efeito acompanha a posição, a rotação horizontal e a escala do modelo. A animação usa o tempo local do replay. Cada ator pode usar um fluxo diferente.
- Os modelos humanoides usam os ossos da cabeça, tronco, braços e pernas quando estão disponíveis. Modelos personalizados com outras proporções, eixos ou nomes de ossos podem precisar de ajustes.
- A rede também reage aos atores no tempo do filme. O placar mostra o valor salvo no mundo. A aura do próprio jogador fica oculta em primeira pessoa e os suportes de armadura continuam sem fluxos.

### Isagi · Direct Shot

1. No filme, posicione o cursor no início da preparação. Na biblioteca de morphs, escolha **Mitow Lock › VFX**. O primeiro estilo é **Isagi** e o efeito é **Direct Shot**.
2. Escolha **Original** para a explosão ciano com estilhaços ou **Espiral** para três fitas em hélice. O flash de alto contraste pode ser desligado em **Flash de impacto**.
3. Para **Modelo**, vincule o morph ao modelo ou a um osso pelas âncoras ou partes do BBS. Em **Jogador**, o efeito segue a raiz do ator vinculado ou do próprio replay. Em **Cenário**, use um replay próprio no ponto do campo. A base é a posição e a direção do replay no início do efeito.
4. Em **Geral**, ajuste a posição e a rotação XYZ. O eixo de avanço local é +Z. A origem padrão fica nos pés do ator. Use o deslocamento para alinhar o impacto com a bola, que você anima separadamente no BBS.
5. Ajuste escala, cor, intensidade e transparência. Branco mantém a paleta original. Transparência 0 mantém o efeito visível e 1 o oculta.
6. A duração padrão é de **30 ticks** (1,5 s). O flash começa no tick 9 e a expansão no 10,5. Para acertar um contato no tick 60, por exemplo, defina o início em 51. Alterar a duração redimensiona o tempo de todas as fases. Sem filme aberto, o botão mostra **Abra um filme** e preserva o início manual. Ao reutilizar um morph salvo, use **Iniciar no cursor** para reposicioná-lo.
7. Use a trilha **Ativo** para ligar e desligar o efeito. Uma transição de desligado para ligado dispara uma nova execução. **Loop** repete o ciclo enquanto o morph estiver ativo. A prévia individual do editor repete a animação para facilitar o ajuste.

O efeito é cinematográfico. Não cria a bola, a animação de chute do ator ou física de jogo.

## Custom Player Models

O suporte a CPM é opcional. Com o Custom Player Models 0.6.27a para Forge 1.20.1, selecione o modelo do jogador no CPM e equipe o fluxo no peitoral. O contorno usa a geometria do modelo. A posição dos efeitos de rosto e membros acompanha as partes do personagem.

Para usar o morph CPM no BBS FS 2.7, instale também o cpmbbsaddon 0.4.2. No morph, deixe o modelo vazio para acompanhar o modelo equipado ou selecione um arquivo da pasta `player_models`. Mantenha os arquivos `.cpmmodel` disponíveis na máquina em que reproduzir o filme. O projeto editável `.cpmproject` não é necessário para reproduzir o modelo exportado.

A gravação usa a mesma trilha de peitoral dos outros atores. Os efeitos usam as raízes de cabeça, corpo, braços e pernas do CPM. Partes extras, por exemplo cabelo e acessórios, podem cobrir a aura ou a máscara, dependendo do formato do modelo.

## Testar as auras

1. Coloque `mitowlock-0.33.1.jar` na pasta `mods` do perfil Forge 1.20.1. Se estiver atualizando, substitua o JAR antigo. Em um servidor Forge, instale o mod também no servidor.
2. Abra a aba **Mitow Lock** no Criativo pelo ícone da bola azul e branca. Os peitorais ficam abaixo da faixa azul **FLOWS**. Com comandos habilitados, obtenha o Ace Eater com `/give @s mitowlock:ace_eater_flow`, o Wild Card com `/give @s mitowlock:wild_card_flow`, o Demon Wings com `/give @s mitowlock:demon_wings_flow`, o Contrarian com `/give @s mitowlock:contrarian_flow` e o Snake com `/give @s mitowlock:snake_flow`.
3. Clique com o botão direito com o item na mão ou coloque-o no slot do peitoral. Sua aura aparece em terceira pessoa e no boneco do inventário. Para desligar a aura, retire o item do slot.
4. Os fluxos não podem ser colocados em suportes de armaduras. Para recuperar um fluxo colocado em uma versão anterior, clique no peito do suporte com a mão vazia.

Os peitorais ocupam o slot como itens cosméticos invisíveis. O traje do jogador fica visível, e a aura aparece em quem estiver equipado e visível para a câmera. Os nomes de exibição ficam em inglês, em negrito e com gradientes que acompanham as paletas das auras.

## Ajustes das versões 0.16.1 a 0.16.3

- **Demon Wings** usa chamas curtas presas aos braços e às pernas. As asas têm camadas com profundidades diferentes para manter o volume na diagonal.
- **Ace Eater** usa um novo atlas de plasma na versão 0.16.3. As chamas substituem as faixas curvas que apareciam de perfil durante o giro.
- **Wild Card** mantém uma volta a cada 0,82 segundo. A visão em terceira pessoa do próprio jogador compensa o giro horizontal da câmera. A órbita dos outros jogadores continua em coordenadas do mundo.

## Renderização

Cada efeito usa texturas próprias desenhadas em planos ou faixas no espaço 3D, em dois lotes de renderização. A partir de 15 blocos, o detalhe é reduzido. A aura deixa de ser desenhada fora do campo de visão ou a 36 blocos de distância.

Em primeira pessoa, a aura do próprio jogador fica oculta. As auras dos outros jogadores continuam visíveis. No inventário normal e no inventário pessoal do Criativo, a aura acompanha o boneco e fica recortada à área da prévia.

Desde a versão 0.13.1, o mod desenha as auras em uma camada transparente própria, após o processamento do mundo. A cor vem das texturas e do efeito, sem iluminação do ambiente ou neblina. A camada aproveita a profundidade do cenário e do modelo no inventário para respeitar os obstáculos. A composição preserva as cores nas áreas densas e mantém transparência nas bordas suaves.

Na versão 0.13.4, as chamas de Dribbler, o plasma de Snake e as ondas e faíscas de Contrarian passam também sobre o corpo em terceira pessoa e no inventário. As camadas dianteiras adicionais ficam fora da visão em primeira pessoa. O X de Snake continua envolvendo o tronco.

A versão 0.13.3 corrige o deslocamento das dez auras nas versões 0.13.1 e 0.13.2. A orientação da câmera é copiada durante a renderização do mundo e usada ao compor as auras depois dos shaders. O teste com Oculus e Complementary Reimagined está descrito no [guia de continuidade](HANDOFF.md). Outros pacotes precisam de verificação individual.

## Desenvolvimento

Abra esta pasta como projeto Gradle com um JDK 17 de 64 bits. Para compilar, coloque o JAR do BBS FS 2.7 para 1.20.1 em `libs/bbs-2.7-1.20.1.jar` ou defina `BBS_FS_JAR` com o caminho absoluto do arquivo. A dependência é `compileOnly`. O JAR distribuído não inclui o BBS e os fluxos e blocos continuam independentes dele. Execute no PowerShell.

```powershell
.\gradlew.bat build
```

Para abrir o cliente de desenvolvimento, execute `.\gradlew.bat runClient` separadamente. O cliente de teste usa `run/client` e o build gera `build/libs/mitowlock-0.33.1.jar`.

## Ícone da aba

A bola da aba está em `src/main/resources/assets/mitowlock/textures/item/tab_icon.png`. Ela foi criada com a ferramenta de geração de imagens integrada e reduzida a 64 × 64 pixels para o jogo, com transparência.

> Create a new clean 2D inventory icon based on the attached soccer ball for the Creative tab of a Minecraft mod. The attachment is the style and subject reference. Draw one round, white soccer ball with bold blue-indigo segmented panel accents, near-black seams and outer outline, and restrained cool gray hand-painted cel shading. Keep the frontal round silhouette, high contrast and simple readable large panel details at 16–32 pixels. Use an original arrangement of the blue accents. Center the ball in a square canvas, filling about 86% of both dimensions. Provide a genuinely transparent background and a clean edge. No text, logos, surface, cast shadow, scene, border or extra object.

## Faixa FLOWS

A classe FlowCreativeSection desenha a faixa de 162 × 18 pixels em degradê de azul-marinho a azul-celeste. O título FLOWS é desenhado separadamente em branco com sombra.

A aba mantém a faixa **FLOWS** fixa no topo. A faixa **CENÁRIO** aparece no fim da lista de fluxos, na mesma aba. Cada raridade começa em uma nova fileira, na ordem da tabela abaixo. Role para ver as fileiras seguintes. Raridades sem itens ainda não ocupam espaço.

## Bordas de raridade

Cada fluxo recebe uma borda de um pixel nas laterais e na base do slot. A cor fica mais intensa em direção à base. O Forge desenha a borda no inventário, no Criativo e na barra de acesso rápido. O recurso funciona sem o mod Item Borders.

| Raridade | Cor da borda | Fluxos disponíveis | Fluxos previstos |
| --- | --- | --- | --- |
| Rare | Azul com ciano | Puzzle, Lightning | — |
| Epic | Roxo com magenta | Genius, Stealth, Monster, Ice | — |
| Legendary | Dourado | Magician Flow, Dribbler, Demon Wings, Wild Card, Crow, Trap | — |
| Mythic | Vermelho | Snake, King's Authority, Contrarian, Bee Freestyle | — |
| World Class | Prata com branco | Emperor, Demon King, Destructive Impulses, Awakened Genius, Singularity, Ace Eater, Master of All Trades | — |
| Master | Arco-íris | Butterfly Dancer, Crown Messenger, Godspeed | — |

## Ícones dos peitorais

Os 26 peitorais usam o emblema de Flow, com tintas da cor de cada aura. O modelo compartilhado usa três camadas de 128 × 128 pixels para a cor de base, o acento e os reflexos claros.

### Retratos da versão 0.10.0

Os sete retratos dessa versão foram redesenhados com o gerador de imagens integrado a partir dos ícones enviados.

Cada chamada usou o prompt abaixo com uma linha `Subject` e o retrato correspondente como referência.

> Create a new polished 2D anime chibi inventory icon, redrawn at high definition from the provided portrait reference. One character only. Preserve the supplied character's identity, hair shape and colors, and recognizable clothing palette. Cute oversized head with very short upper shoulders, centered and front or slight three-quarter view. Smooth confident dark ink lines, clear flat two-tone cel shading, large readable eyes, a clean silhouette at 16 to 32 pixels, strong broad shapes with only a little fine detail. Crisp anime illustration, no pixel-art blocks, no painterly blur. Square image with the hair fully visible and generous clear margin on every side. Genuinely transparent alpha background. No lettering, logo, frame, aura, extra props, drop shadow, white outline, or backdrop. Reference image is identity and palette guidance for the new drawing.

- `Subject: Sae. Deep auburn, gently wavy centre-parted hair opening around the brow, turquoise-green eyes, quiet expression and a pale athletic collar with dark trim.`
- `Subject: Rin. Deep green-black hair with a heavy unbroken fringe, narrow teal eyes, cool reserved expression, navy warm-up jacket with a deep red high collar.`
- `Subject: Karasu. Dark purple-blue hair with a pointed upswept top and sharply angled long side fringe, eyes partly hidden, red-maroon and navy high collared training shirt.`
- `Subject: Bachira. Rounded dark brown hair with mustard-yellow underlayers around both sides, playful golden eyes and a tiny grin, dark royal-blue warm-up top.`
- `Subject: Chigiri. Vivid crimson long sweeping hair that flows out beyond one shoulder, side fringe over one eye, visible rosy-red eye, pale skin and dark blue athletic shirt.`
- `Subject: Kaiser. Pale sand-blond hair with vivid cool-blue ends framing his face at both shoulders, blue eyes, a confident little smile, dark red and black high-collar athletic jacket with restrained amber trim.`
- `Subject: Isagi. Short tousled dark navy-black hair and a jagged side fringe, open dark-blue eyes, focused expression, pale skin and dark royal-blue athletic jersey.`
