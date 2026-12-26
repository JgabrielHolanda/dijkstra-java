# Caminho mínimo com Dijkstra

Projeto acadêmico de Matemática Aplicada à Computação. A aplicação calcula a rota de menor custo entre dois vértices de um grafo não direcionado. O terminal mostra o peso de cada trecho e a janela Swing destaca a rota em vermelho.

![Grafo de seis vértices com o caminho de 0 a 4 passando por 2](grafo.png)

## Como executar

Na pasta do projeto, use o JDK 21. Não há dependências externas.

```sh
java GrafoDijkstra.java
```

A origem padrão é 0 e o destino é 4. Para escolher outro par, informe dois números de 0 a 5. Para usar apenas o terminal, acrescente a opção `--terminal` antes dos números.

```sh
java GrafoDijkstra.java 1 5
java GrafoDijkstra.java --terminal 0 4
```

Sem ambiente gráfico, o resultado aparece apenas no terminal.

## Exemplo

```text
Caminho mínimo: [0, 2, 4]
0 -> 2 | Distância: 32
2 -> 4 | Distância: 4
Distância total: 36
```

A rota 0 → 1 → 3 → 2 → 4 também chega ao destino, mas custa 51. O algoritmo compara a soma dos pesos dos trechos.

## Como funciona

A matriz de adjacência representa 6 vértices e 9 arestas. Cada peso positivo indica uma ligação. O zero representa a ausência de aresta, portanto esta implementação não aceita arestas de custo zero ou negativo.

A cada passo, o algoritmo seleciona o vértice ainda não visitado de menor distância conhecida. Se passar por ele reduz o custo até um vizinho, atualiza a distância e guarda o predecessor. Ao chegar ao destino, reconstrói o caminho de trás para frente. Se não houver rota, devolve uma lista vazia.

A busca leva O(V²) no pior caso e usa O(V) de espaço auxiliar, além da matriz. As posições dos vértices na tela são fixas para este exemplo.

## Testes

```sh
javac -encoding UTF-8 GrafoDijkstra.java TesteDijkstra.java
java TesteDijkstra
```

O teste compara os custos dos 36 pares de origem e destino com Floyd-Warshall, confere as arestas percorridas e verifica um caso com dois vértices desconectados. Para regenerar a imagem acima, execute `java TesteDijkstra --imagem`.
