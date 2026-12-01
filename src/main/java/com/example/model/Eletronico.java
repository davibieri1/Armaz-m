package com.example.model;

import java.io.Serializable;

public class Eletronico extends Produto implements Fragil, Serializable {
    private int voltagem;
    private int tempoDeGarantia;

    public Eletronico(String nome, String descricao, double precoUnitario, double peso, int quantEmEstoque,
            int estoqueMin,
            double tempoDeSeparacao, int voltagem, int tempoDeGarantia) {
        super(nome, descricao, precoUnitario, peso, quantEmEstoque, estoqueMin, tempoDeSeparacao);
        setVoltagem(voltagem);
        setTempoDeGarantia(tempoDeGarantia);
    }

    public double calcularTaxaManuseio() {
        double taxa = getPrecoUnitario() * (5.0 / 100.0);
        return taxa;
    }

    public double getTaxaEmbalagemEspecial() {
        return 4.00;
    }

    public String getInstrucoesManuseio() {
        return "Manter longe de umidade e impactos. Não empilhar caixas sobre o produto."
                + "Transportar na embalagem original.";
    }

    public String exibirDetalhes() {
        return "Produto: " + getNome() + "  ||  " + getDescricao() + "  ||  Voltagem: " + voltagem
                + "  ||  Tempo de garantia: " + tempoDeGarantia + "  ||  Preço: " + getPrecoUnitario() + "  ||  Peso: "
                + getPeso() + " Kg  ||  Quantidade Disponível: " + getQuantEmEstoque() + "  ||  Tempo de separação: "
                + getTempoDeSeparacao() + ".";
    }

    public int getVoltagem() {
        return voltagem;
    }

    public void setVoltagem(int voltagem) {
        if (voltagem == 110 || voltagem == 220) {
            this.voltagem = voltagem;
        }
    }

    public int getTempoDeGarantia() {
        return tempoDeGarantia;
    }

    public void setTempoDeGarantia(int tempoDeGarantia) {
        if (tempoDeGarantia >= 0 && tempoDeGarantia <= 60) {
            this.tempoDeGarantia = tempoDeGarantia;
        }
    }

}
