package br.ufjf.dcc025.entities;

import br.ufjf.dcc025.enums.House;

public class Targaryen extends Character {
    public Targaryen(String nome) {
        super(nome, House.TARGARYEN);
    }

    @Override
    public double calcularDano(Character alvo) {
        // Dano ignora defesa base (Armor Pen)
        double dano = casa.getAtaqueBase();

        if (dano < 0) dano = 0;
        return dano;
    }
}
