package com.example.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Alimento extends ProdutoPerecivel implements Serializable {
    private String categoria;
    private boolean organico;

    public Alimento(String nome, String descricao, double precoUnitario, double peso, int quantEmEstoque,
            int estoqueMin,
            double tempoDeSeparacao, LocalDate dataDeValidade, double temperaturaDeConservacao, String categoria,
            boolean organico) {

        super(nome, descricao, precoUnitario, peso, quantEmEstoque, estoqueMin, tempoDeSeparacao, dataDeValidade,
                temperaturaDeConservacao);
        setCategoria(categoria);
        this.organico = organico;
    }

    public double calcularTaxaManuseio() {
        double taxa = getPrecoUnitario() * (2.0 / 100.0);
        return taxa;
    }

    @Override
    public String exibirDetalhes() {
        return "Produto: " + getNome() + "  ||  " + getDescricao() + "  ||  Categoria: " + categoria
                + "  ||  Orgânico: " + organico + "  ||  Preço: " + getPrecoUnitario()
                + "  ||  Validade: " + getDataDeValidade() + "  ||  Temperatura: " + getTemperaturaDeConservacao()
                + "  ||  Peso: " + getPeso() + " Kg  ||  Quantidade Disponível: " + getQuantEmEstoque()
                + "  ||  Tempo de separação: " + getTempoDeSeparacao() + ".";
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (categoria != null)
            this.categoria = categoria;
    }

    public boolean isOrganico() {
        return organico;
    }

    public void setOrganico(boolean organico) {
        this.organico = organico;
    }

}
