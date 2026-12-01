package com.example.model;

import java.io.Serializable;
import java.time.LocalDate;

public class Bebida extends ProdutoPerecivel implements Fragil, Serializable {
    private double volume;
    private boolean alcoolica;

    public Bebida(String nome, String descricao, double precoUnitario, double peso, int quantEmEstoque,
            int estoqueMin,
            double tempoDeSeparacao, LocalDate dataDeValidade, double temperaturaDeConservacao, double volume,
            boolean alcoolica) {
        super(nome, descricao, precoUnitario, peso, quantEmEstoque, estoqueMin, tempoDeSeparacao, dataDeValidade,
                temperaturaDeConservacao);
        setVolume(volume);
        this.alcoolica = alcoolica;
    }

    public double getTaxaEmbalagemEspecial() {
        return 4.00;
    }

    public String getInstrucoesManuseio() {
        return "Não agitar nem tombar. Manter em posição vertical. Proteger de impactos e manter na temperatura de "
                + getTemperaturaDeConservacao() + " graus.";
    }

    public double calcularTaxaManuseio() {
        double taxa = getPrecoUnitario() * (3.0 / 100.0);
        return taxa;
    }

    @Override 
    public String exibirDetalhes(){
        return "Produto: " + getNome() + "  ||  " + getDescricao() + "  ||  Preço: " + getPrecoUnitario()
                +"  ||  Volume: "+volume+"  ||  Bebida Alcoólica: "+alcoolica+ "  ||  Validade: " + getDataDeValidade() + "  ||  Temperatura: " + getTemperaturaDeConservacao()
                + "  ||  Peso: " + getPeso() + " Kg  ||  Quantidade Disponível: " + getQuantEmEstoque()
                + "  ||  Tempo de separação: " + getTempoDeSeparacao() + ".";
    }

    public double getVolume() {
        return volume;
    }

    public void setVolume(double volume) {
        if (volume > 0) {
            this.volume = volume;
        } else {
            System.out.println("Volume inválido.");
        }
    }

    public boolean isAlcoolica() {
        return alcoolica;
    }

    public void setAlcoolica(boolean alcoolica) {
        this.alcoolica = alcoolica;
    }

}
