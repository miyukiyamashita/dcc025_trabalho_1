package br.ufjf.dcc025.entities;

import br.ufjf.dcc025.enums.House;

public class Stark extends Character {
    public Stark(String nome) {
        super(nome, House.STARK);
      
    }

    @Override
    public double calcularDano(Character alvo) {
        // Dano base: ataque do Stark - defesa do alvo
        double dano = casa.getAtaqueBase() - alvo.getCasa().getDefesaBase();

        if (dano < 0) dano = 0;

        // A redução de dano dos STARK é aplicada no método receberDano()
        return dano;
    }
}
