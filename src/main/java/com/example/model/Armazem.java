package com.example.model;

import java.io.Serializable;
import java.util.ArrayList;

public class Armazem implements GerenciavelEstoque, Serializable {

    private String nome;
    private Endereco endereco;
    private ArrayList<Produto> produtos;
    private double capacidadeMax;
    private int ultimoCodigo;

    public Armazem(String nome, Endereco endereco, double capacidadeMax, int ultimoCodigo) {
        setNome(nome);
        setEndereco(endereco);
        setCapacidadeMax(capacidadeMax);
        setUltimoCodigo(ultimoCodigo);
        this.produtos = new ArrayList<>();
    }

    public Armazem(String nome, String rua, int numero, String cidade,
                   double capacidadeMax, int ultimoCodigo) {
        this(nome, new Endereco(rua, numero, cidade), capacidadeMax, ultimoCodigo);
    }

    public int gerarProximoCodigo() {
        ultimoCodigo++;
        return ultimoCodigo;
    }

    public boolean adicionarProduto(Produto p) {
        if (p == null || produtos.contains(p)) {
            return false;
        }
        double cap = p.getQuantEmEstoque()*p.getPeso();
        cap += calcularCapacidadeOcupada(); 
        if(cap > capacidadeMax){
            return false;
        }
        p.setCodigo(gerarProximoCodigo());
        produtos.add(p);
        return true;
    }

    public boolean removerProduto(Produto p) {
        if (produtos.contains(p)) {
            produtos.remove(p);
            return true;
        }
        return false;
    }

    public Produto buscarProduto(int codigo) {
        for (Produto p : produtos) {
            if (p.getCodigo() == codigo) {
                return p;
            }

        }
        return null;
    }

    @Override
    public boolean atualizarProduto(int codigo, String nome, String descricao,
            double preco, double peso, int estoqueMin,
            double tempoSeparacao) {

        Produto p = buscarProduto(codigo);
        if (p == null) {
            return false;
        }

        if (nome == null || nome.trim().length() < 3) {
            return false;
        }
        if (descricao == null) {
            return false;
        }
        if (preco <= 0 || peso <= 0 || tempoSeparacao <= 0 || estoqueMin < 0) {
            return false;
        }

        double ocupado = 0;
        for (Produto item : produtos) {
            ocupado += item.getPeso() * item.getQuantEmEstoque();
        }

        double acrescimo = (peso - p.getPeso()) * p.getQuantEmEstoque();
        if (ocupado + acrescimo > capacidadeMax) {
            return false;
        }

        p.setNome(nome);
        p.setDescricao(descricao);
        p.setPrecoUnitario(preco);
        p.setPeso(peso);
        p.setEstoqueMin(estoqueMin);
        p.setTempoDeSeparacao(tempoSeparacao);
        return true;
    }

    public double calcularCapacidadeOcupada() {
        double cap = 0;
        for (Produto p : produtos) {
            cap += (p.getQuantEmEstoque() * p.getPeso());
        }
        return cap;
    }

    public double calcularEspacoDisponivel() {
        double esp = capacidadeMax - calcularCapacidadeOcupada();
        return esp;
    }

    public boolean reabastecerProduto(Produto p, int quant) {
        if (p == null || !produtos.contains(p) || quant <= 0) {
            return false;
        }
        double cap = quant * p.getPeso();
        cap += calcularCapacidadeOcupada();
        if(cap > capacidadeMax){
            return false;
        }
        p.reabastecer(quant);
        return true;
    }

    public ArrayList<Produto> listarProdutosEstoqueBaixo() {
        ArrayList<Produto> estoqueBaixo = new ArrayList<>();
        for (Produto p : produtos) {
            if (p.estoqueBaixo()) {
                estoqueBaixo.add(p);
            }
        }

        return estoqueBaixo;
    }

    public ArrayList<Produto> listarProdutosVencidos() {
        ArrayList<Produto> vencidos = new ArrayList<>();
        for (Produto p : produtos) {
            if (p instanceof ProdutoPerecivel) {
                ProdutoPerecivel vencido = (ProdutoPerecivel) p;
                if (vencido.estaVencido()) {
                    vencidos.add(p);
                }
            }
        }
        return vencidos;
    }

    public ArrayList<Produto> listarProdutosDisponiveis() {
        ArrayList<Produto> disp = new ArrayList<>();
        for (Produto p : produtos) {
            if (p.getQuantEmEstoque() > 0) {
                disp.add(p);
            }
        }
        return disp;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if ( nome != null && nome.trim().length() >= 3 )
            this.nome = nome;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public void setEndereco(Endereco endereco) {
        if (endereco != null)
            this.endereco = endereco;
    }

    public ArrayList<Produto> getProdutos() {
        return produtos;
    }

    public void setProdutos(ArrayList<Produto> produtos) {
        if (produtos == null)
            return;
        for (Produto p : produtos) {
            if (p == null) {
                return;
            }
        }
        this.produtos = produtos;
    }

    public double getCapacidadeMax() {
        return capacidadeMax;
    }

    public void setCapacidadeMax(double capacidadeMax) {
        if (capacidadeMax > 0)
            this.capacidadeMax = capacidadeMax;
    }

    public int getUltimoCodigo() {
        return ultimoCodigo;
    }

    public void setUltimoCodigo(int ultimoCodigo) {
        this.ultimoCodigo = ultimoCodigo;
    }

}
