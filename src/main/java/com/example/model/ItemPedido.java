package com.example.model;

import java.io.Serializable;

public class ItemPedido implements Serializable {
    private Produto produto;
    private int quantidade;

    public ItemPedido(Produto produto, int quantidade) {
        setProduto(produto);
        setQuantidade(quantidade);
    }

    public double calcularValorItem() {
        double valor = 0;
        if (produto == null) {
            return 0;
        }
        if (produto instanceof Fragil) {
            Fragil fragil = (Fragil) produto;
            valor = (produto.getPrecoUnitario() + produto.calcularTaxaManuseio() + fragil.getTaxaEmbalagemEspecial())
                    * quantidade;
            return valor;
        }
        valor = (produto.getPrecoUnitario() + produto.calcularTaxaManuseio()) * quantidade;
        return valor;
    }

    public double calcularTempoSeparacao() {
        if (produto == null) {
            return 0;
        }
        double temp = produto.getTempoDeSeparacao() * quantidade;
        return temp;
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        if (produto != null)
            this.produto = produto;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        if (produto != null) {
            if (quantidade > 0 && quantidade <= produto.getQuantEmEstoque()) {
                this.quantidade = quantidade;
            }
        }
    }
}
