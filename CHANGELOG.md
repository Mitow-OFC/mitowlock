# Histórico de atualizações

[Guia de continuidade](HANDOFF.md) · [Uso e instalação](README.md)

## 0.33.1 — 16/12/2026

- O botão Iniciar no cursor fica desabilitado sem filme e verifica o cursor de novo ao clicar. Selecionar o mesmo valor não dispara outra edição. Removida a notificação dupla de edição.
- O BBS FS 2.7 tenta consultar os replays de um filme nulo ao salvar o histórico do painel. Quando essa falha específica ocorre, o campo do VFX pode mudar sem gerar uma entrada de desfazer. Outras exceções continuam visíveis.
- Build e teste isolado da ação do botão com cursor ausente, repetido, em zero e em outro tick. Falta repetir o clique no cliente. O visual permanece igual ao da versão anterior e ainda não foi aprovado.

## 0.33.0 — 16/12/2026

### Isagi · Direct Shot

- Novo morph visual VFX em Mitow Lock na paleta do BBS FS 2.7. A única habilidade é Direct Shot do Isagi base. Original cria uma expansão de energia e Espiral acrescenta três fitas helicoidais. Há preparação elétrica, flash opcional, estrelas e poeira.
- Controles de estilo, efeito, variante, modo, escala, cor, intensidade, transparência, ativação, início, duração e loop. Transformações e vínculos usam o BBS.
- Modelo herda a matriz da parte. Jogador acompanha a raiz do ator. Cenário amostra a posição do replay no começo da ativação. O relógio usa o cursor do filme e as trilhas Ativo e Visível.
- A compilação requer o JAR do BBS FS como dependência local. A integração continua opcional na instalação do mod.

### Testes e limites

- Build com JDK 17 e Forge 47.4.28. O registro comum e o do cliente também foram exercitados fora do jogo sem o BBS no classpath. O comando `java -cp build/libs/mitowlock-0.33.0.jar tools/CheckShot.java` verificou 135.316 amostras de fase com e sem loop.
- Em uma instância isolada com BBS FS, Connector, Forgified Fabric API, CPM, Embeddium, Oculus e Complementary Reimagined, foram verificados o registro, a abertura do painel, a cópia do morph, cor, escala, transparência, duração e intensidade, os três modos em replay móvel, pausa, retorno ao quadro, fim do ciclo, loop e reativação por trilha. O exportador de mundo do BBS gravou os dois replays em 1152 × 648 a 60 FPS com o flash. A captura usou um ator CPM e um replay VFX separado. Depois da gravação, foram ajustados os destaques em cores personalizadas e o enquadramento da prévia individual.
- Ainda falta conferir o encaixe na bola e em ossos de modelos do projeto, a exportação pelo painel do editor, o servidor dedicado e o cliente sem BBS nesta versão. A animação do chute e a trajetória da bola ficam a cargo de quem monta o filme. Nenhuma habilidade de jogo foi adicionada.

## 0.32.0 — Estado documentado em 16/12/2026

- **Cenário.** O placar editável começa em 0 - 0 e aceita de 0 a 999 por lado. O servidor salva e sincroniza os valores. Os números têm altura uniforme e brilho no estádio. A prévia do editor usa texto nítido. Gol e placar usam nomes estilizados.
- **Gol.** Os impactos usam as superfícies de colisão da rede. A integração com o BBS FS consulta o tempo de cada replay, inclusive ao voltar a um quadro anterior.
- **Verificações.** Compilação Forge, colocação e remoção nas quatro direções, 470 testes de contato, verificação numérica de um milhão de pares de placar e teste em jogo de 0 - 0 e 2 - 13. O replay de teste usou um ator CPM. Consulte os limites dos testes em [HANDOFF.md](HANDOFF.md).
- **Próximo passo.** A gravação do Direct Shot foi analisada e tem detalhes suficientes para servir de referência. A implementação do morph VFX e da habilidade continua em espera.

## 0.31.1

- Gol e fluxos passaram a compartilhar uma aba do Criativo. A seção CENÁRIO vem depois dos fluxos Master.

## 0.31.0

- Gol de estádio com rede flexível, reação proporcional ao impacto, abertura livre e remoção da estrutura inteira.
- Substituição dos fios individuais por painéis texturizados e uma miniatura própria para reduzir o custo de renderização.

## Até 0.30.1

- 26 fluxos equipáveis, bordas por raridade, ícones e nomes em gradiente, prévia de inventário e suporte a shaders.
- Integrações opcionais com BBS FS, Custom Player Models e cpmbbsaddon. O suporte de armaduras e a aura local em primeira pessoa ficaram desativados.

Os marcos anteriores ao primeiro commit foram reconstruídos a partir dos arquivos do projeto e dos testes registrados. Este histórico não pretende enumerar cada build intermediário.
