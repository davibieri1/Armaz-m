#Projeto Armazém

Sistema de gestão de armazém desenvolvido em Java com JavaFX, aplicando os conceitos de Programação Orientada a Objetos.

Disciplina: Programação 2 | Prof. Pedro Girotto
Centro Universitário do Estado do Pará | Engenharia de Computação
##Desenvolvedor
-Davi Lasmar Bieri
## Funcionalidades

**Gerente do Armazém:** cadastra o armazém, cadastra, edita, remove e reabastece produtos (alimentos, bebidas e eletrônicos), vê alertas de estoque baixo e produtos vencidos, e salva as alterações.

**Cliente:** vê os armazéns, escolhe produtos e quantidades, vê o total e o tempo estimado de espera, e finaliza o pedido.

## Primeiro acesso

1. Na tela de login, clique em **Criar conta** e cadastre um **Gerente**.
2. Entre como Gerente, cadastre o armazém e alguns produtos.
3. Saia, crie uma conta de **Cliente** e faça um pedido.

Os dados são salvos no arquivo `dados-armazen.ser`, criado na pasta de execução.

## Estrutura

- `model`: classes de domínio (sem dependência do JavaFX)
- `controller`: controladores das telas
- `persistencia`: salvar e carregar dados
- `resources`: telas FXML
- `docs`: diagrama UML
