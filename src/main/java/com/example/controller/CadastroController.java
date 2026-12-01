package com.example.controller;

import java.io.IOException;

import com.example.App;
import com.example.model.Cliente;
import com.example.model.GerenteArmazem;
import com.example.model.Sistema;
import com.example.model.Usuario;
import com.example.persistencia.Repositorio;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class CadastroController {

    @FXML private TextField campoNome;
    @FXML private TextField campoEmail;
    @FXML private PasswordField campoSenha;
    @FXML private ComboBox<String> comboTipoUsuario;

    @FXML
    private void initialize() {
        comboTipoUsuario.setItems(FXCollections.observableArrayList("Cliente", "Gerente"));
    }

    @FXML
    private void cadastrar() {
        String nome = campoNome.getText() == null ? "" : campoNome.getText().trim();
        String email = campoEmail.getText() == null ? "" : campoEmail.getText().trim();
        String senha = campoSenha.getText();
        String tipo = comboTipoUsuario.getValue();

        if (nome.length() < 3) {
            mostrarErro("Informe um nome com pelo menos 3 caracteres.");
            return;
        }
        int arroba = email.indexOf('@');
        if (arroba <= 0 || arroba == email.length() - 1) {
            mostrarErro("Informe um e-mail válido.");
            return;
        }
        if (senha == null || senha.length() < 6) {
            mostrarErro("A senha deve ter pelo menos 6 caracteres.");
            return;
        }
        if (tipo == null) {
            mostrarErro("Selecione o tipo de conta.");
            return;
        }

        for (Usuario usuario : Sistema.getUsuarios()) {
            if (usuario != null && usuario.getEmail() != null
                    && usuario.getEmail().equalsIgnoreCase(email)) {
                mostrarErro("Já existe uma conta cadastrada com esse e-mail.");
                return;
            }
        }

        Usuario novoUsuario = "Gerente".equals(tipo)
                ? new GerenteArmazem(nome, email, senha)
                : new Cliente(nome, email, senha);
        Sistema.getUsuarios().add(novoUsuario);

        try {
            Repositorio.salvar();
        } catch (IOException e) {
            Sistema.getUsuarios().remove(novoUsuario);
            mostrarErro("Não foi possível salvar o cadastro: " + e.getMessage());
            return;
        }

        mostrarInformacao("Conta cadastrada com sucesso.");
        voltar();
    }

    @FXML
    private void voltar() {
        try {
            App.setRoot("login");
        } catch (IOException e) {
            mostrarErro("Não foi possível abrir o login: " + e.getMessage());
        }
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
