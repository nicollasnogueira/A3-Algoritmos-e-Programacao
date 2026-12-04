# A3 - Algoritmos e Programação

## HR Digital Transformation Advisor

Trabalho acadêmico da UC Algoritmos e Programação, da Universidade Anhembi Morumbi, sobre o desafio HR Path e a seleção de módulos do SAP SuccessFactors.

O programa analisa necessidades de RH e recomenda módulos com base na gravidade dos problemas, na quantidade de colaboradores e nas dependências entre módulos. A interface gráfica em Java Swing permite informar os dados da empresa e visualizar as recomendações e as etapas de implantação.

## Integrantes

- Nicollas Nogueira Fernandes — RA: 1252625635
-Henrique de Paula · RA 12526216401


## Arquivos

- `src/SelecaoModulosSuccessFactors.java`: algoritmo de recomendação e quatro cenários de teste.
- `src/TelaPrincipal.java`: interface gráfica, baseada na tela fornecida pelo professor, integrada ao algoritmo.

## Como executar

É necessário ter o JDK 11 ou superior instalado. Abra um terminal na pasta do repositório e execute:

```bash
cd src
javac -encoding UTF-8 SelecaoModulosSuccessFactors.java TelaPrincipal.java
java TelaPrincipal
```

Para executar os quatro cenários no terminal, depois de compilar:

```bash
java SelecaoModulosSuccessFactors
```

Na interface, clique em **Carregar case HR Path** para preencher o exemplo de 2.500 colaboradores e depois em **Analisar** para visualizar o relatório. Também é possível informar outros dados e selecionar as necessidades de RH.

Este é um protótipo acadêmico de apoio à decisão, sem integração com sistemas reais do SAP.
