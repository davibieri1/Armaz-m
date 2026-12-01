package com.example.model;

import java.io.Serializable;
import java.util.ArrayList;

public class Pedido implements Serializable {
    private ArrayList<ItemPedido> itens;
    private Cliente cliente;
    private Armazem armazem;
    private String status;

    public Pedido( Cliente cliente, Armazem armazem) {
        this.itens = new ArrayList<>();
        setCliente(cliente);
        setArmazem(armazem);
        setStatus("ABERTO");
    }

    public boolean adicionarItem(Produto p, int quantidade) {

        if (p == null || quantidade <= 0) {
            System.out.println("Pedido inválido.");
            return false;
        }

        for (ItemPedido item : itens) {
            if (item.getProduto() == p) {
                int novaQuantidade = item.getQuantidade() + quantidade;
                if (novaQuantidade > p.getQuantEmEstoque()) {
                    System.out.println("Pedido inválido.");
                    return false;
                }
                item.setQuantidade(novaQuantidade);
                return true;
            }
        }

        if (quantidade > p.getQuantEmEstoque()) {
            System.out.println("Pedido inválido.");
            return false;
        }

        itens.add(new ItemPedido(p, quantidade));
        return true;
    }

    public double calcularTotal() {
        double tot = 0;
        for (ItemPedido a : itens) {
            tot += a.calcularValorItem();
        }
        return tot;
    }

    public double calcularTempoEspera() {
        double tot = 0;
        for (ItemPedido a : itens) {
            tot += a.calcularTempoSeparacao();
        }
        return tot;
    }

    public String finalizar() {
        if (status.equals("FINALIZADO")) {
            return "Pedido já finalizado.";
        }

        if (itens.isEmpty()) {
            return "O pedido precisa ter no mínimo 1 item.";
        }

        for (ItemPedido a : itens) {
            Produto p = a.getProduto();
            int qtd = a.getQuantidade();

            if (qtd > p.getQuantEmEstoque()) {
                return "O item " + p.getNome() + " está com problema";
            }
        }

        for (ItemPedido a : itens) {
            Produto p = a.getProduto();
            int qtd = p.getQuantEmEstoque() - a.getQuantidade();
            p.setQuantEmEstoque(qtd);
        }
        setStatus("FINALIZADO");
        return "Pedido Finalizado.";

    }

    public ArrayList<ItemPedido> getItens() {
        return itens;
    }

    public void setItens(ArrayList<ItemPedido> itens) {
        this.itens = itens;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Armazem getArmazem() {
        return armazem;
    }

    public void setArmazem(Armazem armazem) {
        this.armazem = armazem;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status != null)
            this.status = status;
    }

    public String exibirResumo(){
        return "Total do pedido: "+calcularTotal()+" ||  Tempo de espera: "+calcularTempoEspera();
    }

}
