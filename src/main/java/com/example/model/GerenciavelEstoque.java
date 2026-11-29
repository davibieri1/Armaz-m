package com.example.model;

public interface GerenciavelEstoque {

    public boolean adicionarProduto(Produto p);
    public boolean removerProduto(Produto p);
    public Produto buscarProduto(int codigo);
    public boolean atualizarProduto(int codigo, String nome, String descricao,
                                    double preco, double peso, int estoqueMin,
                                    double tempoSeparacao);

}
