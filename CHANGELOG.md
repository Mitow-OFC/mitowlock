# Histórico de atualizações

[Guia de continuidade](HANDOFF.md) · [Uso e instalação](README.md)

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
