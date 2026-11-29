package com.example.model;

public class GerenteArmazem extends Usuario {
    private Armazem armazem;

    public GerenteArmazem(String nome, String email, String senha){
        super(nome, email, senha);
        this.armazem = null;
    }
   
    public boolean possuiArmazem(){
        return armazem != null;
    }

    public String exibirDetalhes(){
        return "Gerente: "+getNome()+"  ||  Email: "+getEmail()+"  ||  Senha: "+getSenha()+"  ||  Armazém: "+armazem;
    }

    public Armazem getArmazem() {
        return armazem;
    }

    public void setArmazem(Armazem armazem) {
        this.armazem = armazem;
    }

    
}
