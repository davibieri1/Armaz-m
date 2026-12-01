package com.example.model;
import java.io.Serializable;
import java.util.ArrayList;
public class Cliente extends Usuario implements Serializable {

    private ArrayList<Pedido> pedidos;
    public Cliente(String nome, String email, String senha){
        super(nome, email, senha);
        this.pedidos = new ArrayList<>();
    }

    public boolean adicionarPedido(Pedido p){
        if(p == null || pedidos.contains(p)){
            return false;
        }
        pedidos.add(p);
        return true;
    }

    public String exibirDetalhes(){
        return "Cliente: "+getNome()+"  ||  Email: "+getEmail()+"  ||  Senha: "+getSenha()+"  ||  Pedidos: "+getPedidos();
    }

    public ArrayList<Pedido> getPedidos() {
        return pedidos;
    }
    
}
