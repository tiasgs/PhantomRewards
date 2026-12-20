# PhantomReward

Plugin para Paper que permite ao jogador desativar os phantoms depois de concluir a conquista **Dois Pássaros, Uma Flechada**.

## Como funciona

1. O jogador conclui a conquista `minecraft:adventure/two_birds_one_arrow`.
2. O comando `/phantoms` é liberado para esse jogador.
3. Ao usar o comando, os phantoms deixam de perseguir e causar dano ao jogador.
4. O jogador pode usar o comando novamente para permitir que os phantoms apareçam normalmente.

Quando todos os jogadores próximos estiverem protegidos, o plugin também impede o surgimento de novos phantoms naquela área.

## Requisitos

1. Paper 1.21 ou superior.
2. Java 21 ou superior.

Não é necessário instalar outros plugins.

## Instalação

1. Baixe o arquivo JAR na página de versões.
2. Coloque o arquivo na pasta `plugins` do servidor.
3. Inicie o servidor.
4. Edite `plugins/PhantomReward/config.yml` se quiser alterar as configurações.

## Comandos

1. `/phantoms` ativa ou desativa a proteção contra phantoms. Permissão: `phantomreward.use`.
2. `/phantoms reload` recarrega as configurações. Permissão: `phantomreward.admin`.

## Configuração

```yaml
settings:
  clear-radius: 64
  spawn-check-radius: 96

messages:
  prefix: "&8[&5Phantoms&8] &7"
  player-only: "&cEste comando só pode ser usado por jogadores."
  no-permission: "&cVocê não tem permissão para usar este comando."
  locked: "&cVocê precisa concluir a conquista &fDois Pássaros, Uma Flechada &cpara usar este comando."
  unlocked: "&aVocê liberou o comando &f/phantoms&a."
  disabled: "&aOs phantoms foram desativados para você."
  enabled: "&eOs phantoms podem voltar a aparecer para você."
  reloaded: "&aConfigurações recarregadas."
```

As preferências dos jogadores ficam salvas em `plugins/PhantomReward/data.yml`.

## Compilação

É necessário ter o JDK 21 e o Maven instalados.

```bash
mvn clean package
```

O arquivo compilado ficará na pasta `target`.

## Licença

Este projeto é distribuído sob a licença MIT. Consulte o arquivo [LICENSE](LICENSE).
