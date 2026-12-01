<h1 align="center">📦 Projeto Armazém</h1>

<p align="center">
  Sistema de gestão de armazém com interface gráfica, feito em <b>Java + JavaFX</b><br>
  aplicando os pilares da Programação Orientada a Objetos.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-25-orange?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java">
  <img src="https://img.shields.io/badge/JavaFX-UI-blue?style=for-the-badge&logo=java&logoColor=white" alt="JavaFX">
  <img src="https://img.shields.io/badge/Maven-Build-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white" alt="Maven">
</p>

<p align="center">
  🎓 Centro Universitário do Estado do Pará · Engenharia de Computação<br>
  👨‍🏫 Prof. Pedro Girotto · Programação 2
</p>

---

## 🙎 Desenvolvedor

| Integrante | GitHub |

| DAVI LASMAR BIERI | [@davibieri1](https://github.com/davibieri1) |

---

## ✨ Funcionalidades

**🧑‍💼 Gerente:** cadastra o armazém, cadastra, edita, remove e reabastece produtos, vê alertas de estoque baixo e vencidos, e salva as alterações.

**🛒 Cliente:** vê os armazéns, escolhe produtos e quantidades, vê total e tempo de espera, e finaliza o pedido.

---

## 🖼️ Telas

<table>
  <tr>
    <td align="center"><b>🔐 Login</b><br><img src="docs/telas/login.png" width="100%"></td>
    <td align="center"><b>🚨 Alertas do Gerente</b><br><img src="docs/telas/gerente-produtos.png" width="100%"></td>
  </tr>
  <tr>
    <td align="center"><b>➕ Cadastro de produto</b><br><img src="docs/telas/gerente-cadastro.png" width="100%"></td>
    <td align="center"><b>🛒 Pedido do Cliente</b><br><img src="docs/telas/cliente-pedido.png" width="100%"></td>
  </tr>
</table>

## 🧩 Conceitos de POO aplicados

| Conceito | Onde aparece |
|---|---|
| 🔒 Encapsulamento | Atributos privados com validação nos `set` e construtores |
| 🧬 Herança multinível | `Produto` → `ProdutoPerecivel` → `Alimento` / `Bebida` |
| 🎭 Polimorfismo | `calcularTaxaManuseio()` e `exibirDetalhes()` |
| 🔌 Interfaces | `Fragil` e `GerenciavelEstoque` |
| 🧱 Composição | `Armazem` ◆ `Endereco`, `Pedido` ◆ `ItemPedido` |
| 🔗 Agregação | `Armazem` ◇ `Produto`, `Pedido` ◇ `Cliente` |

---

## 🚀 Como executar

Requisitos: **JDK 25**, **Maven 3.9+** e **Git**.

```bash
git clone https://github.com/USUARIO/REPOSITORIO.git
cd REPOSITORIO
mvn javafx:run
```

---

## 📐 Diagrama UML

<p align="center">
  <img src="docs/Diagrama_UML_Armazém.drawio.png" alt="Diagrama UML" width="100%">
</p>
