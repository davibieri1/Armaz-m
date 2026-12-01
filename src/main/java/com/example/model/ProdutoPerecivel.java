package com.example.model;

import java.time.LocalDate;
import java.io.Serializable;

public abstract class ProdutoPerecivel extends Produto implements Serializable {
    private LocalDate dataDeValidade;
    private double temperaturaDeConservacao;

    public ProdutoPerecivel(String nome, String descricao, double precoUnitario, double peso, int quantEmEstoque,
            int estoqueMin,
            double tempoDeSeparacao, LocalDate dataDeValidade, double temperaturaDeConservacao) {
        super(nome, descricao, precoUnitario, peso, quantEmEstoque, estoqueMin, tempoDeSeparacao);
        setDataDeValidade(dataDeValidade);
        setTemperaturaDeConservacao(temperaturaDeConservacao);
    }

    public boolean reabastecer(int quant, LocalDate novaValidade) {

        if (quant <= 0 || novaValidade == null || novaValidade.isBefore(LocalDate.now())) {
            return false;
        }
        super.reabastecer(quant);
        if (dataDeValidade == null || novaValidade.isBefore(dataDeValidade)) {
            setDataDeValidade(novaValidade);
        }
        return true;
    }

    public boolean estaVencido() {
        return dataDeValidade != null && dataDeValidade.isBefore(LocalDate.now());
    }

    @Override
    public String exibirDetalhes() {
        return "Produto: " + getNome() + "  ||  " + getDescricao() + "  ||  Preço: " + getPrecoUnitario()
                + "  ||  Validade: " + dataDeValidade + "  ||  Temperatura: " + temperaturaDeConservacao
                + "  ||  Peso: " + getPeso() + " Kg  ||  Quantidade Disponível: " + getQuantEmEstoque()
                + "  ||  Tempo de separação: " + getTempoDeSeparacao() + ".";
    }

    public LocalDate getDataDeValidade() {
        return dataDeValidade;
    }

    public void setDataDeValidade(LocalDate dataDeValidade) {
        if (dataDeValidade != null && !dataDeValidade.isBefore(LocalDate.now()))
            this.dataDeValidade = dataDeValidade;
    }

    public double getTemperaturaDeConservacao() {
        return temperaturaDeConservacao;
    }

    public void setTemperaturaDeConservacao(double temperaturaDeConservacao) {
        if (temperaturaDeConservacao > 0 && temperaturaDeConservacao <= 25)
            this.temperaturaDeConservacao = temperaturaDeConservacao;
    }

}
