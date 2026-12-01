package com.example.controller;

import com.example.App;
import com.example.model.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.io.IOException;

public class LoginController {

    @FXML private TextField campoEmail;
    @FXML private PasswordField campoSenha;

    @FXML
    private void entrar() {
        String email = campoEmail.getText();
        String senha = campoSenha.getText();

        if (email == null || email.trim().isEmpty() || senha == null || senha.isEmpty()) {
            mostrarErro("Informe o e-mail e a senha.");
            return;
        }

        for (Usuario usuario : Sistema.getUsuarios()) {
            if (usuario != null && usuario.autenticar(email.trim(), senha)) {
                Sistema.setUsuarioLogado(usuario);
                try {
                    if (usuario instanceof GerenteArmazem) {
                        App.setRoot("gerente");
                    } else if (usuario instanceof Cliente) {
                        App.setRoot("cliente");
                    }
                } catch (IOException e) {
                    mostrarErro("Não foi possível abrir a tela: " + e.getMessage());
                }
                return;
            }
        }

        mostrarErro("E-mail ou senha incorretos.");
    }

    @FXML
    private void irParaCadastro() throws IOException {
        App.setRoot("cadastro");
    }

    private void mostrarErro(String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setHeaderText(null);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }
}
