package br.ufjf.dcc025.entities;

import br.ufjf.dcc025.enums.House;

public class Lannister extends Character {
    public Lannister(String nome) {
        super(nome, House.LANNISTER);
    }

    @Override
    public double calcularDano(Character alvo) {
        // Dano base com bônus de ataque: (ataqueBase * 1.15) - defesa do alvo
        double dano = (casa.getAtaqueBase() * (1 + casa.getBonusAtaque())) - alvo.getCasa().getDefesaBase();

        if (dano < 0) dano = 0;
        return dano;
    }
}
