package com.example.controller;

import java.io.IOException;
import java.util.ArrayList;

import com.example.App;
import com.example.model.Armazem;
import com.example.model.Cliente;
import com.example.model.ItemPedido;
import com.example.model.Pedido;
import com.example.model.Produto;
import com.example.model.ProdutoPerecivel;
import com.example.model.Sistema;
import com.example.model.Usuario;
import com.example.persistencia.Repositorio;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

public class ClienteController {

    @FXML private VBox painelCliente;
    @FXML private ComboBox<Armazem> comboArmazens;
    @FXML private TableView<Produto> tabelaProdutos;
    @FXML private TableColumn<Produto, Integer> colunaCodigoProduto;
    @FXML private TableColumn<Produto, String> colunaNomeProduto;
    @FXML private TableColumn<Produto, Double> colunaPrecoProduto;
    @FXML private TableColumn<Produto, Integer> colunaEstoqueProduto;
    @FXML private TextField campoQuantidade;
    @FXML private TableView<ItemPedido> tabelaPedido;
    @FXML private TableColumn<ItemPedido, String> colunaNomeItem;
    @FXML private TableColumn<ItemPedido, Integer> colunaQuantidadeItem;
    @FXML private TableColumn<ItemPedido, Double> colunaTotalItem;
    @FXML private Label rotuloTotal;
    @FXML private Label rotuloTempoEspera;

    private Cliente cliente;
    private Pedido pedido;
    private final ObservableList<Produto> produtos = FXCollections.observableArrayList();
    private final ObservableList<ItemPedido> itensPedido = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        Usuario usuario = Sistema.getUsuarioLogado();
        if (!(usuario instanceof Cliente)) {
            mostrarErro("A sessão atual não pertence a um cliente.");
            painelCliente.setDisable(true);
            return;
        }

        cliente = (Cliente) usuario;
        configurarTabelas();
        configurarComboArmazens();
        comboArmazens.setItems(FXCollections.observableArrayList(Sistema.getArmazens()));
        comboArmazens.valueProperty().addListener((observable, anterior, selecionado) -> {
            if (pedido != null && pedido.getItens().isEmpty()) {
                pedido = null;
            }
            carregarProdutos(selecionado);
        });

        if (comboArmazens.getItems().isEmpty()) {
            mostrarInformacao("Ainda não há armazéns cadastrados.");
        } else {
            comboArmazens.getSelectionModel().selectFirst();
        }
        atualizarResumo();
    }

    @FXML
    private void adicionarAoPedido() {
        Armazem armazem = comboArmazens.getValue();
        Produto produto = tabelaProdutos.getSelectionModel().getSelectedItem();
        if (armazem == null || produto == null) {
            mostrarErro("Selecione um armazém e um produto disponível.");
            return;
        }

        try {
            int quantidade = Integer.parseInt(campoQuantidade.getText().trim());
            if (quantidade <= 0) {
                mostrarErro("A quantidade deve ser maior que zero.");
                return;
            }

            if (pedido == null) {
                pedido = new Pedido(cliente, armazem);
            }
            if (!pedido.adicionarItem(produto, quantidade)) {
                mostrarErro("Quantidade inválida ou maior que o estoque disponível.");
                return;
            }

            itensPedido.setAll(pedido.getItens());
            tabelaPedido.refresh();
            comboArmazens.setDisable(true);
            atualizarResumo();
        } catch (NumberFormatException e) {
            mostrarErro("Informe uma quantidade inteira válida.");
        }
    }

    @FXML
    private void finalizarPedido() {
        if (pedido == null || pedido.getItens().isEmpty()) {
            mostrarErro("Adicione pelo menos um produto ao pedido.");
            return;
        }

        String resultado = pedido.finalizar();
        if (!"Pedido Finalizado.".equals(resultado)) {
            mostrarErro(resultado);
            return;
        }

        if (!cliente.getPedidos().contains(pedido)) {
            cliente.adicionarPedido(pedido);
        }

        try {
            Repositorio.salvar();
            mostrarInformacao("Pedido finalizado e salvo.");
        } catch (IOException e) {
            mostrarErro("O pedido foi finalizado, mas não foi possível salvar os dados: " + e.getMessage());
        }

        pedido = null;
        itensPedido.clear();
        tabelaPedido.refresh();
        comboArmazens.setDisable(false);
        carregarProdutos(comboArmazens.getValue());
        atualizarResumo();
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

    private void configurarTabelas() {
        colunaCodigoProduto.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().getCodigo()));
        colunaNomeProduto.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().getNome()));
        colunaPrecoProduto.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().getPrecoUnitario()));
        colunaEstoqueProduto.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().getQuantEmEstoque()));
        colunaNomeItem.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().getProduto().getNome()));
        colunaQuantidadeItem.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().getQuantidade()));
        colunaTotalItem.setCellValueFactory(c ->
                new ReadOnlyObjectWrapper<>(c.getValue().calcularValorItem()));
        tabelaProdutos.setItems(produtos);
        tabelaPedido.setItems(itensPedido);
    }

    private void configurarComboArmazens() {
        StringConverter<Armazem> conversor = new StringConverter<>() {
            @Override
            public String toString(Armazem armazem) {
                return armazem == null ? "" : armazem.getNome();
            }

            @Override
            public Armazem fromString(String texto) {
                return null;
            }
        };
        comboArmazens.setConverter(conversor);
        comboArmazens.setCellFactory(lista -> new ListCell<>() {
            @Override
            protected void updateItem(Armazem armazem, boolean vazio) {
                super.updateItem(armazem, vazio);
                setText(vazio || armazem == null ? null : conversor.toString(armazem));
            }
        });
        comboArmazens.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Armazem armazem, boolean vazio) {
                super.updateItem(armazem, vazio);
                setText(vazio || armazem == null ? null : conversor.toString(armazem));
            }
        });
    }

    private void carregarProdutos(Armazem armazem) {
        produtos.clear();
        if (armazem == null) {
            return;
        }
        ArrayList<Produto> disponiveis = armazem.listarProdutosDisponiveis();
        for (Produto produto : disponiveis) {
            if (!(produto instanceof ProdutoPerecivel perecivel) || !perecivel.estaVencido()) {
                produtos.add(produto);
            }
        }
    }

    private void atualizarResumo() {
        double total = pedido == null ? 0 : pedido.calcularTotal();
        double tempo = pedido == null ? 0 : pedido.calcularTempoEspera();
        rotuloTotal.setText(String.format("Total: R$ %.2f", total));
        rotuloTempoEspera.setText(String.format("Tempo de espera: %.2f", tempo));
    }

    private void mostrarErro(String mensagem) {
        exibirAlerta(Alert.AlertType.ERROR, mensagem);
    }

    private void mostrarInformacao(String mensagem) {
        exibirAlerta(Alert.AlertType.INFORMATION, mensagem);
    }

    private void exibirAlerta(Alert.AlertType tipo, String mensagem) {
        Alert alerta = new Alert(tipo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }
}
