package com.example.persistencia;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import com.example.model.Armazem;
import com.example.model.Sistema;
import com.example.model.Usuario;

public class Repositorio {
    public static final String CAMINHO_DADOS = "dados-armazem.ser";

    public static void salvar() throws IOException {
        try (ObjectOutputStream saida = new ObjectOutputStream(new FileOutputStream(CAMINHO_DADOS))) {
            saida.writeObject(new DadosSistema(Sistema.getUsuarios(), Sistema.getArmazens()));
        }
    }

    public static void carregar() throws IOException, ClassNotFoundException {
        if (!Files.exists(Path.of(CAMINHO_DADOS))) {
            return;
        }
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(CAMINHO_DADOS))) {
            Object dados = entrada.readObject();
            if (!(dados instanceof DadosSistema estado)) {
                throw new IOException("O arquivo não contém os dados do sistema.");
            }
            Sistema.carregarDados(estado.usuarios, estado.armazens);
        }
    }

    private static class DadosSistema implements Serializable {
        private static final long serialVersionUID = 1L;

        private final ArrayList<Usuario> usuarios;
        private final ArrayList<Armazem> armazens;

        private DadosSistema(ArrayList<Usuario> usuarios, ArrayList<Armazem> armazens) {
            this.usuarios = usuarios;
            this.armazens = armazens;
        }
    }
}
