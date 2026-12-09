# jogo-da-velha-java
Jogo da Velha e Lig 4 em Java
Projeto de programação orientada a objetos com dois jogos de terminal: Jogo da Velha e Lig 4. As regras e dimensões de cada jogo são carregadas de arquivos JSON.

Requisitos
JDK instalado.
Apache Maven instalado.

Terminal aberto na pasta principal do projeto, onde está o arquivo pom.xml.
Estrutura do projeto
src/Main.java — ponto de entrada e controle da partida.
src/GameConfig.java — classes que representam as configurações dos jogos.
src/GameLoader.java — carregamento do arquivo JSON.
games/jogo-da-velha.json — configuração do Jogo da Velha.
games/connect_four.json — configuração do Lig 4.
diagrama-de-classes-jogo-da-velha.png — diagrama de classes.

Para compilar o projeto
No terminal, na pasta que contém o pom.xml, execute:
mvn compile

Para jogar o Jogo da Velha, execute:
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java "-Dexec.mainClass=Main" "-Dexec.args=games/jogo-da-velha.json"
Na sua vez, informe a linha e a coluna. As posições são numeradas a partir de 1.

Para jogar o Lig 4, execute:
mvn org.codehaus.mojo:exec-maven-plugin:3.5.0:java "-Dexec.mainClass=Main" "-Dexec.args=games/connect_four.json"
Na sua vez, informe a coluna. A peça ocupa a posição livre mais baixa daquela coluna, seguindo a regra de gravidade do Lig 4.

Organização do código:
Main inicia o programa e usa o arquivo de configuração indicado.
GameConfig representa as informações carregadas do JSON, como nome do jogo, dimensões, símbolos e regras.
GameLoader lê a configuração do jogo.
Game controla a partida, solicita as jogadas, alterna os jogadores e encerra o jogo quando há vitória ou empate.
Board representa o tabuleiro, aplica as jogadas e verifica vitória ou empate.
Player representa cada jogador e seu símbolo.

Diagrama de classes
O diagrama está salvo em docs/diagram-de-classes-jogo-da-velha-e-lig-4.png

Repositório
Para conferir o estado do repositório, execute:
git status

Os arquivos gerados pelo Maven, como target/, devem permanecer fora do repositório, conforme indicado no .gitignore.

