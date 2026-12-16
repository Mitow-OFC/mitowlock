# Continuidade do Mitow Lock

Leia [HANDOFF.md](HANDOFF.md) e a entrada mais recente de [CHANGELOG.md](CHANGELOG.md) antes de começar. Siga o pedido atual do responsável pelo projeto. A existência de uma referência de vídeo ou de um plano não inicia uma implementação.

## A cada atualização concluída

1. Confira a versão em `gradle.properties` e compile com o wrapper. Preserve os IDs existentes e a compatibilidade sem os mods opcionais.
2. Revise o aviso no topo de `README.md`. Registre versão, data, entregas, correções, testes reais, limites e pendências em `CHANGELOG.md`.
3. Atualize `HANDOFF.md` com o estado real, decisões, mudanças de integração, referências necessárias, próximo passo e o que continua em espera. Mantenha as instruções de build reproduzíveis.
4. Revise o diff e os arquivos incluídos. Mantenha código, recursos, modelos do mod e documentação juntos no GitHub. Confirme o commit remoto antes de dizer que a atualização foi publicada. Preserve a visibilidade privada. Não inclua credenciais, perfis pessoais, vídeos brutos, caches ou mods de terceiros.
5. No ambiente do responsável, ao entregar uma versão do mod, copie o JAR para a pasta `outputs` e abra a pasta no Explorador com o JAR selecionado. Informe o que foi testado e o que ainda exige teste. Se a entrega for apenas documentação, não gere uma nova versão do mod.

Use uma instância isolada para testes em jogo. Evite interromper uma sessão ativa. Preserve a janela de teste aberta depois das verificações, salvo orientação diferente.
