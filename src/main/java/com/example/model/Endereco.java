package com.example.model;

import java.io.Serializable;

public class Endereco implements Serializable {
    private String rua;
    private int numero;
    private String cidade;

    public Endereco(String rua, int numero, String cidade){
        setRua(rua);
        setNumero(numero);
        setCidade(cidade);
    }

    public String getRua() {
        return rua;
    }

    public void setRua(String rua) {
        if( rua!=null && rua.trim().length()>=3 ){
            this.rua = rua;
        }
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        if(numero >0){
            this.numero = numero;
        }
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        if(cidade !=null && cidade.trim().length()>=3 ){
            this.cidade = cidade;
        }
    }

    
}
