package com.example.model;

import java.time.LocalDate;

public class App {
    public static void main(String[] args) {
        Endereco e1 = new Endereco("Rua das Oliveiras", 23, "Monte Cruz");
        Armazem a1 = new Armazem("Barraca", e1, 3000, 0);
        Alimento Arroz = new Alimento("Arroz", "Carboidrato simples", 25, 5, 10, 5, 2, LocalDate.now().plusMonths(6), 25, "Grão", true);
        Eletronico Monitor = new Eletronico("Monitor", "Monitor 24 polegadas fHD", 800, 5, 11, 2, 5, 110, 6);
        Cliente Anton = new Cliente("Anton", "Anton10@yahoo.com", "Anton123");
        a1.adicionarProduto(Monitor);
        a1.adicionarProduto(Arroz);
        
        Pedido p1 = new Pedido(Anton, a1);
        p1.adicionarItem(Arroz,10);
        p1.adicionarItem(Monitor, 2);
        System.out.println(p1.finalizar());
        System.out.println(p1.exibirResumo());
        System.out.println(a1.calcularCapacidadeOcupada());
    }
}
