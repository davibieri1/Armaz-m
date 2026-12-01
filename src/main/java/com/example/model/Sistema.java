package com.example.model;

import java.util.ArrayList;

public class Sistema {
    private static ArrayList<Usuario> usuarios = new ArrayList<>();
    private static ArrayList<Armazem> armazens = new ArrayList<>();
    private static Usuario usuarioLogado;

    public static ArrayList<Usuario> getUsuarios() {
        return usuarios;
    }

    public static ArrayList<Armazem> getArmazens() {
        return armazens;
    }

    public static boolean adicionarArmazem(Armazem armazem) {
        if (armazem == null || armazens.contains(armazem)) {
            return false;
        }
        return armazens.add(armazem);
    }

    public static void carregarDados(ArrayList<Usuario> usuariosSalvos, ArrayList<Armazem> armazensSalvos) {
        if (usuariosSalvos == null || armazensSalvos == null) {
            throw new IllegalArgumentException("As listas de usuários e armazéns não podem ser nulas.");
        }
        usuarios = usuariosSalvos;
        armazens = armazensSalvos;
        usuarioLogado = null;
    }

    public static Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public static void setUsuarioLogado(Usuario u) {
        usuarioLogado = u;
    }
}

