package com.example.controller;

import java.io.IOException;
import java.time.LocalDate;

import com.example.App;
import com.example.model.Alimento;
import com.example.model.Armazem;
import com.example.model.Bebida;
import com.example.model.Eletronico;
import com.example.model.GerenteArmazem;
import com.example.model.Produto;
import com.example.model.ProdutoPerecivel;
import com.example.model.Sistema;
import com.example.model.Usuario;
import com.example.persistencia.Repositorio;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.layout.VBox;
import javafx.beans.property.ReadOnlyObjectWrapper;

public class GerenteController {

    @FXML private VBox formularioArmazem;
    @FXML private VBox painelArmazem;
    @FXML private TextField campoNomeArmazem;
    @FXML private TextField campoRua;
    @FXML private TextField campoNumero;
    @FXML private TextField campoCidade;
    @FXML private TextField campoCapacidade;
    @FXML private Label rotuloArmazem;

    @FXML private ComboBox<String> comboTipo;
    @FXML private TextField campoNomeProduto;
    @FXML private TextField campoDescricao;
    @FXML private TextField campoPreco;
    @FXML private TextField campoPeso;
    @FXML private TextField campoQuantidade;
    @FXML private TextField campoEstoqueMin;
    @FXML private TextField campoTempoSeparacao;

    @FXML private VBox camposPereciveis;
    @FXML private VBox camposAlimento;
    @FXML private VBox camposBebida;
    @FXML private VBox camposEletronico;
    @FXML private DatePicker campoValidade;
    @FXML private TextField campoTemperatura;
    @FXML private TextField campoCategoria;
    @FXML private CheckBox checkOrganico;
    @FXML private TextField campoVolume;
    @FXML private CheckBox checkAlcoolica;
    @FXML private ComboBox<Integer> comboVoltagem;
    @FXML private TextField campoGarantia;
    @FXML private Button botaoAdicionarProduto;
    @FXML private Button botaoSalvarEdicao;
    @FXML private Button botaoCancelarEdicao;

    @FXML private TableView<Produto> tabelaProdutos;
    @FXML private TableColumn<Produto, Integer> colunaCodigo;
    @FXML private TableColumn<Produto, String> colunaNome;
    @FXML private TableColumn<Produto, String> colunaTipo;
    @FXML private TableColumn<Produto, Double> colunaPreco;
    @FXML private TableColumn<Produto, Integer> colunaQuantidade;
    @FXML private TableColumn<Produto, Integer> colunaEstoqueMin;
    @FXML private TableColumn<Produto, String> colunaValidade;

    private GerenteArmazem gerente;
    private Armazem armazem;
    private Produto produtoEditando;
    private final ObservableList<Produto> produtos = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        Usuario usuario = Sistema.getUsuarioLogado();
        if (!(usuario instanceof GerenteArmazem)) {
            mostrarErro("A sessão atual não pertence a um gerente.");
            formularioArmazem.setDisable(true);
            painelArmazem.setDisable(true);
            return;
        }

        gerente = (GerenteArmazem) usuario;
        comboTipo.setItems(FXCollections.observableArrayList("Alimento", "Bebida", "Eletrônico"));
        comboTipo.getSelectionModel().selectFirst();
        comboVoltagem.setItems(FXCollections.observableArrayList(110, 220));
        comboVoltagem.getSelectionModel().selectFirst();
        comboTipo.setOnAction(event -> atualizarCamposEspecificos());
        configurarTabela();
        atualizarCamposEspecificos();

        if (gerente.possuiArmazem()) {
            exibirPainelArmazem(gerente.getArmazem());
        } else {
            mostrarPainel(formularioArmazem, true);
            mostrarPainel(painelArmazem, false);
        }
    }

    @FXML
    private void cadastrarArmazem() {
        try {
            String nome = textoObrigatorio(campoNomeArmazem, "nome do armazém");
            String rua = textoObrigatorio(campoRua, "rua");
            String cidade = textoObrigatorio(campoCidade, "cidade");
            int numero = Integer.parseInt(textoObrigatorio(campoNumero, "número"));
            double capacidade = Double.parseDouble(textoObrigatorio(campoCapacidade, "capacidade"));

            if (nome.length() < 3 || rua.length() < 3 || cidade.length() < 3 || numero <= 0
                    || !Double.isFinite(capacidade) || capacidade <= 0) {
                mostrarErro("Confira os dados: nome, rua e cidade precisam ter ao menos 3 caracteres; "
                        + "número e capacidade devem ser positivos.");
                return;
            }

            Armazem novoArmazem = new Armazem(nome, rua, numero, cidade, capacidade, 0);
            gerente.setArmazem(novoArmazem);
            if (!Sistema.adicionarArmazem(novoArmazem)) {
                gerente.setArmazem(null);
                mostrarErro("Não foi possível registrar este armazém.");
                return;
            }

            try {
                Repositorio.salvar();
            } catch (IOException e) {
                Sistema.getArmazens().remove(novoArmazem);
                gerente.setArmazem(null);
                mostrarErro("Não foi possível salvar o armazém: " + e.getMessage());
                return;
            }

            exibirPainelArmazem(novoArmazem);
        } catch (NumberFormatException e) {
            mostrarErro("Número e capacidade devem conter valores numéricos válidos.");
        } catch (IllegalArgumentException e) {
            mostrarErro(e.getMessage());
        }
    }

    @FXML
    private void adicionarProduto() {
        if (produtoEditando != null) {
            mostrarErro("Finalize ou cancele a edição antes de adicionar outro produto.");
            return;
        }
        try {
            String nome = textoObrigatorio(campoNomeProduto, "nome do produto");
            String descricao = textoObrigatorio(campoDescricao, "descrição");
            double preco = Double.parseDouble(textoObrigatorio(campoPreco, "preço"));
            double peso = Double.parseDouble(textoObrigatorio(campoPeso, "peso"));
            int quantidade = Integer.parseInt(textoObrigatorio(campoQuantidade, "quantidade"));
            int estoqueMin = Integer.parseInt(textoObrigatorio(campoEstoqueMin, "estoque mínimo"));
            double tempo = Double.parseDouble(textoObrigatorio(campoTempoSeparacao, "tempo de separação"));

            if (nome.length() < 3 || !Double.isFinite(preco) || preco <= 0
                    || !Double.isFinite(peso) || peso <= 0 || quantidade < 0
                    || estoqueMin < 0 || !Double.isFinite(tempo) || tempo <= 0) {
                mostrarErro("Confira os dados comuns do produto. Preço, peso e tempo devem ser positivos; "
                        + "quantidade e estoque mínimo não podem ser negativos.");
                return;
            }

            Produto produto = criarProduto(nome, descricao, preco, peso, quantidade, estoqueMin, tempo);
            if (produto == null) {
                return;
            }
            if (!armazem.adicionarProduto(produto)) {
                mostrarErro("Produto não adicionado. Verifique se há capacidade disponível no armazém.");
                return;
            }
            produtos.add(produto);
            tabelaProdutos.refresh();
        } catch (NumberFormatException e) {
            mostrarErro("Preencha os campos numéricos com valores válidos.");
        } catch (IllegalArgumentException e) {
            mostrarErro(e.getMessage());
        }
    }

    @FXML
    private void editarProduto() {
        if (produtoEditando != null) {
            mostrarErro("Salve ou cancele a edição atual antes de selecionar outro produto.");
            return;
        }
        Produto selecionado = tabelaProdutos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarErro("Selecione um produto para editar.");
            return;
        }

        produtoEditando = selecionado;
        campoNomeProduto.setText(selecionado.getNome());
        campoDescricao.setText(selecionado.getDescricao());
        campoPreco.setText(Double.toString(selecionado.getPrecoUnitario()));
        campoPeso.setText(Double.toString(selecionado.getPeso()));
        campoQuantidade.setText(Integer.toString(selecionado.getQuantEmEstoque()));
        campoEstoqueMin.setText(Integer.toString(selecionado.getEstoqueMin()));
        campoTempoSeparacao.setText(Double.toString(selecionado.getTempoDeSeparacao()));
        campoQuantidade.setDisable(true);
        comboTipo.setDisable(true);

        if (selecionado instanceof Alimento alimento) {
            comboTipo.getSelectionModel().select("Alimento");
            preencherCamposPereciveis(alimento);
            campoCategoria.setText(alimento.getCategoria());
            checkOrganico.setSelected(alimento.isOrganico());
        } else if (selecionado instanceof Bebida bebida) {
            comboTipo.getSelectionModel().select("Bebida");
            preencherCamposPereciveis(bebida);
            campoVolume.setText(Double.toString(bebida.getVolume()));
            checkAlcoolica.setSelected(bebida.isAlcoolica());
        } else if (selecionado instanceof Eletronico eletronico) {
            comboTipo.getSelectionModel().select("Eletrônico");
            comboVoltagem.setValue(eletronico.getVoltagem());
            campoGarantia.setText(Integer.toString(eletronico.getTempoDeGarantia()));
        }

        mostrarPainel(botaoAdicionarProduto, false);
        mostrarPainel(botaoSalvarEdicao, true);
        mostrarPainel(botaoCancelarEdicao, true);
    }

    @FXML
    private void salvarEdicao() {
        if (produtoEditando == null) {
            mostrarErro("Selecione um produto para editar.");
            return;
        }

        try {
            String nome = textoObrigatorio(campoNomeProduto, "nome do produto");
            String descricao = textoObrigatorio(campoDescricao, "descrição");
            double preco = Double.parseDouble(textoObrigatorio(campoPreco, "preço"));
            double peso = Double.parseDouble(textoObrigatorio(campoPeso, "peso"));
            int estoqueMin = Integer.parseInt(textoObrigatorio(campoEstoqueMin, "estoque mínimo"));
            double tempo = Double.parseDouble(textoObrigatorio(campoTempoSeparacao, "tempo de separação"));

            if (nome.length() < 3 || !Double.isFinite(preco) || preco <= 0
                    || !Double.isFinite(peso) || peso <= 0 || estoqueMin < 0
                    || !Double.isFinite(tempo) || tempo <= 0) {
                mostrarErro("Confira os dados: preço, peso e tempo devem ser positivos; "
                        + "estoque mínimo não pode ser negativo.");
                return;
            }

            LocalDate validade = null;
            double temperatura = 0;
            String categoria = null;
            double volume = 0;
            Integer voltagem = null;
            int garantia = 0;

            if (produtoEditando instanceof ProdutoPerecivel) {
                validade = campoValidade.getValue();
                if (validade == null || validade.isBefore(LocalDate.now())) {
                    mostrarErro("Informe uma validade igual ou posterior à data de hoje.");
                    return;
                }
                temperatura = Double.parseDouble(textoObrigatorio(campoTemperatura, "temperatura de conservação"));
                if (!Double.isFinite(temperatura) || temperatura <= 0 || temperatura > 25) {
                    mostrarErro("A temperatura deve ser maior que 0 e no máximo 25 graus.");
                    return;
                }
            }
            if (produtoEditando instanceof Alimento) {
                categoria = textoObrigatorio(campoCategoria, "categoria");
            } else if (produtoEditando instanceof Bebida bebida) {
                volume = Double.parseDouble(textoObrigatorio(campoVolume, "volume"));
                if (!Double.isFinite(volume) || volume <= 0) {
                    mostrarErro("O volume deve ser positivo.");
                    return;
                }
            } else if (produtoEditando instanceof Eletronico) {
                voltagem = comboVoltagem.getValue();
                garantia = Integer.parseInt(textoObrigatorio(campoGarantia, "tempo de garantia"));
                if (voltagem == null || garantia < 0 || garantia > 60) {
                    mostrarErro("Selecione uma voltagem e informe a garantia entre 0 e 60 meses.");
                    return;
                }
            }

            if (!armazem.atualizarProduto(produtoEditando.getCodigo(), nome, descricao,
                    preco, peso, estoqueMin, tempo)) {
                mostrarErro("Não foi possível atualizar. Confira os dados e a capacidade disponível do armazém.");
                return;
            }

            if (produtoEditando instanceof ProdutoPerecivel perecivel) {
                perecivel.setDataDeValidade(validade);
                perecivel.setTemperaturaDeConservacao(temperatura);
            }
            if (produtoEditando instanceof Alimento alimento) {
                alimento.setCategoria(categoria);
                alimento.setOrganico(checkOrganico.isSelected());
            } else if (produtoEditando instanceof Bebida bebida) {
                bebida.setVolume(volume);
                bebida.setAlcoolica(checkAlcoolica.isSelected());
            } else if (produtoEditando instanceof Eletronico eletronico) {
                eletronico.setVoltagem(voltagem);
                eletronico.setTempoDeGarantia(garantia);
            }

            tabelaProdutos.refresh();
            cancelarEdicao();
            mostrarInformacao("Produto atualizado. Use o botão Salvar para persistir as alterações.");
        } catch (NumberFormatException e) {
            mostrarErro("Preencha os campos numéricos com valores válidos.");
        } catch (IllegalArgumentException e) {
            mostrarErro(e.getMessage());
        }
    }

    @FXML
    private void cancelarEdicao() {
        produtoEditando = null;
        campoQuantidade.setDisable(false);
        comboTipo.setDisable(false);
        mostrarPainel(botaoAdicionarProduto, true);
        mostrarPainel(botaoSalvarEdicao, false);
        mostrarPainel(botaoCancelarEdicao, false);
        limparCamposProduto();
    }

    private Produto criarProduto(String nome, String descricao, double preco, double peso,
                                 int quantidade, int estoqueMin, double tempo) {
        String tipo = comboTipo.getValue();
        if ("Eletrônico".equals(tipo)) {
            String garantiaTexto = textoObrigatorio(campoGarantia, "tempo de garantia");
            int garantia = Integer.parseInt(garantiaTexto);
            Integer voltagem = comboVoltagem.getValue();
            if (garantia < 0 || garantia > 60 || voltagem == null) {
                throw new IllegalArgumentException("Garantia deve estar entre 0 e 60 meses e selecione a voltagem.");
            }
            return new Eletronico(nome, descricao, preco, peso, quantidade, estoqueMin, tempo, voltagem, garantia);
        }

        LocalDate validade = campoValidade.getValue();
        if (validade == null || validade.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Informe uma validade igual ou posterior à data de hoje.");
        }
        double temperatura = Double.parseDouble(textoObrigatorio(campoTemperatura, "temperatura de conservação"));
        if (!Double.isFinite(temperatura) || temperatura <= 0 || temperatura > 25) {
            throw new IllegalArgumentException("A temperatura deve ser maior que 0 e no máximo 25 graus.");
        }

        if ("Alimento".equals(tipo)) {
            String categoria = textoObrigatorio(campoCategoria, "categoria");
            return new Alimento(nome, descricao, preco, peso, quantidade, estoqueMin, tempo,
                    validade, temperatura, categoria, checkOrganico.isSelected());
        }
        if ("Bebida".equals(tipo)) {
            double volume = Double.parseDouble(textoObrigatorio(campoVolume, "volume"));
            if (!Double.isFinite(volume) || volume <= 0) {
                throw new IllegalArgumentException("O volume deve ser positivo.");
            }
            return new Bebida(nome, descricao, preco, peso, quantidade, estoqueMin, tempo,
                    validade, temperatura, volume, checkAlcoolica.isSelected());
        }

        throw new IllegalArgumentException("Selecione um tipo de produto.");
    }

    @FXML
    private void removerProduto() {
        Produto selecionado = tabelaProdutos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarErro("Selecione um produto para remover.");
            return;
        }
        if (armazem.removerProduto(selecionado)) {
            produtos.remove(selecionado);
            tabelaProdutos.refresh();
        }
    }

    @FXML
    private void reabastecerProduto() {
        Produto selecionado = tabelaProdutos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarErro("Selecione um produto para reabastecer.");
            return;
        }

        TextInputDialog dialogo = new TextInputDialog();
        dialogo.setTitle("Reabastecer produto");
        dialogo.setHeaderText("Produto: " + selecionado.getNome());
        dialogo.setContentText("Quantidade a adicionar:");
        dialogo.showAndWait().ifPresent(texto -> {
            try {
                int quantidade = Integer.parseInt(texto.trim());
                if (!armazem.reabastecerProduto(selecionado, quantidade)) {
                    mostrarErro("Reabastecimento recusado. Informe uma quantidade positiva e confira a capacidade.");
                    return;
                }
                tabelaProdutos.refresh();
            } catch (NumberFormatException e) {
                mostrarErro("Informe uma quantidade inteira válida.");
            }
        });
    }

    @FXML
    private void salvar() {
        try {
            Repositorio.salvar();
            mostrarInformacao("Alterações salvas.");
        } catch (IOException e) {
            mostrarErro("Não foi possível salvar as alterações: " + e.getMessage());
        }
    }

    @FXML
    private void sair() {
        Sistema.setUsuarioLogado(null);
        try {
            App.setRoot("login");
        } catch (IOException e) {
            mostrarErro("Não foi possível voltar ao login: " + e.getMessage());
        }
    }

    private void exibirPainelArmazem(Armazem armazemAtual) {
        armazem = armazemAtual;
        rotuloArmazem.setText("Armazém: " + armazem.getNome());
        produtos.setAll(armazem.getProdutos());
        tabelaProdutos.setItems(produtos);
        mostrarPainel(formularioArmazem, false);
        mostrarPainel(painelArmazem, true);
    }

    private void preencherCamposPereciveis(ProdutoPerecivel produto) {
        campoValidade.setValue(produto.getDataDeValidade());
        campoTemperatura.setText(Double.toString(produto.getTemperaturaDeConservacao()));
    }

    private void limparCamposProduto() {
        campoNomeProduto.clear();
        campoDescricao.clear();
        campoPreco.clear();
        campoPeso.clear();
        campoQuantidade.clear();
        campoEstoqueMin.clear();
        campoTempoSeparacao.clear();
        campoValidade.setValue(null);
        campoTemperatura.clear();
        campoCategoria.clear();
        checkOrganico.setSelected(false);
        campoVolume.clear();
        checkAlcoolica.setSelected(false);
        campoGarantia.clear();
        comboVoltagem.getSelectionModel().selectFirst();
        comboTipo.getSelectionModel().selectFirst();
    }

    private void configurarTabela() {
        colunaCodigo.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getCodigo()));
        colunaNome.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getNome()));
        colunaTipo.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(tipoProduto(c.getValue())));
        colunaPreco.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getPrecoUnitario()));
        colunaQuantidade.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getQuantEmEstoque()));
        colunaEstoqueMin.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(c.getValue().getEstoqueMin()));
        colunaValidade.setCellValueFactory(c -> {
            Produto produto = c.getValue();
            String validade = produto instanceof ProdutoPerecivel perecivel
                    ? (perecivel.getDataDeValidade() == null
                        ? "Não informada" : perecivel.getDataDeValidade().toString())
                    : "Não perecível";
            return new ReadOnlyObjectWrapper<>(validade);
        });
        tabelaProdutos.setItems(produtos);
        tabelaProdutos.setRowFactory(tabela -> new TableRow<>() {
            @Override
            protected void updateItem(Produto produto, boolean vazio) {
                super.updateItem(produto, vazio);
                if (vazio || produto == null) {
                    setStyle("");
                } else if (produto instanceof ProdutoPerecivel perecivel && perecivel.estaVencido()) {
                    setStyle("-fx-background-color: #ffcdd2;");
                } else if (produto.estoqueBaixo()) {
                    setStyle("-fx-background-color: #fff3cd;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    private String tipoProduto(Produto produto) {
        if (produto instanceof Alimento) return "Alimento";
        if (produto instanceof Bebida) return "Bebida";
        if (produto instanceof Eletronico) return "Eletrônico";
        return "Produto";
    }

    private void atualizarCamposEspecificos() {
        String tipo = comboTipo.getValue();
        boolean perecivel = "Alimento".equals(tipo) || "Bebida".equals(tipo);
        mostrarPainel(camposPereciveis, perecivel);
        mostrarPainel(camposAlimento, "Alimento".equals(tipo));
        mostrarPainel(camposBebida, "Bebida".equals(tipo));
        mostrarPainel(camposEletronico, "Eletrônico".equals(tipo));
    }

    private String textoObrigatorio(TextField campo, String nomeCampo) {
        String texto = campo.getText();
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("Preencha o campo " + nomeCampo + ".");
        }
        return texto.trim();
    }

    private void mostrarPainel(Node painel, boolean mostrar) {
        painel.setVisible(mostrar);
        painel.setManaged(mostrar);
    }

    private void mostrarErro(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }

    private void mostrarInformacao(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }
}
