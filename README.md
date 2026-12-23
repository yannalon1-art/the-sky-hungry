# The Sky Hungry
Minecraft Java 1.20.1 / Forge 47.2.20 / Java 17 / mappings oficiais da Mojang.

**Atenção: estas alterações ainda não foram compiladas nem testadas no jogo.**

## Conteúdo da Fase 2
- Oito blocos angelicais/corrompidos estão registrados e podem ser obtidos com `/give @s theskyhungry:<id>`.
- Os cristais `light_crystal` e `red_crystal` emitem luz.
- `/skyhungry observer` invoca o Observador estático para teste; seu ovo aparece na aba de Criativos "Ovos de Criaturas" e pode ser obtido por `/give @s theskyhungry:observer_spawn_egg`.
- O evento automático do céu começa uma vez à noite do terceiro dia e é salvo no mundo; o Observador não surge no mundo normal.
- O ovo e `/skyhungry observer` servem apenas para testes. A aparição narrativa do Observador no céu corrompido depende da dimensão Pesadelo Real, ainda não implementada.
- Os arquivos originais das texturas personalizadas não estão neste checkout; os blocos usam texturas vanilla provisórias e o Observador usa uma textura temporária.
- Templos, ritual, Devorador e Pesadelo Real ainda não estão implementados.

## Compilar no Windows
1. Instale o JDK 17 de 64 bits (Temurin, adoptium.net) e marque a opção que define JAVA_HOME.
2. Dê dois cliques em `compilar.bat`. A primeira vez baixa o Minecraft e o Forge e pode demorar.
3. Copie `build/libs/TheSkyHungry-1.0.0.jar` para a pasta `mods`.

## Compilar sem instalar nada (GitHub)
1. Envie o conteúdo desta pasta (incluindo `.github`) para um repositório.
2. Em Actions, abra "Compilar The Sky Hungry" e use "Run workflow".
   Marque a opção da EULA se quiser também o teste em servidor.
3. Baixe o artefato `TheSkyHungry-jar`.

## Conferir no jogo (cliente)
- [ ] O jogo abre com o mod na lista.
- [ ] `/skyhungry start`: aviso na tela, neblina escura, cinzas e olho no céu.
- [ ] Olhar para cima por 1,5 s: dano, escuridão, lentidão, náusea e sons.
- [ ] Ficar 6 s a céu aberto: levitação e dano.
- [ ] Vacas, ovelhas, porcos, galinhas e aldeões próximos param e voltam ao normal depois.
- [ ] `/give @s theskyhungry:tinted_blindfold`: ao usar, há moldura na tela e a punição por olhar não ocorre.
- [ ] `/skyhungry stop` encerra os efeitos.
- [ ] Sair durante o evento e voltar: nenhum mob fica congelado.
