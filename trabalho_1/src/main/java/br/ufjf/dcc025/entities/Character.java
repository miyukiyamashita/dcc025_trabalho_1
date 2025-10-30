package br.ufjf.dcc025.entities;

import br.ufjf.dcc025.enums.House;
import br.ufjf.dcc025.game.Tabuleiro;

public abstract class Character {
    protected String nome;
    protected House casa;
    protected int vidaAtual;
    protected boolean vivo = true;
    protected int linha;
    protected int coluna;
    
    private Tabuleiro tabuleiro;

    public Character(String nome, House casa) {
        this.nome = nome;
        this.casa = casa;
        this.vidaAtual = casa.getVidaMaxima();
    }

    public abstract double calcularDano(Character alvo);

    public void receberDano(double dano) {
        if (dano <= 0) return;

        if (this.casa == House.STARK) {
            dano *= (1 + casa.getReducaoDano()); // ex: -0.2 => reduz 20%
        }
        vidaAtual -= dano;
        if (vidaAtual <= 0) {
            vidaAtual = 0;
            vivo = false;
        }
    }

    public int calcularDistancia(Character atacante, Character oponente){
        int difLin = Math.abs(atacante.getLinha() - oponente.getLinha());
        int difCol = Math.abs(atacante.getColuna() - oponente.getColuna());

        return Math.max(difLin, difCol); 
    }

    public boolean calcularAlcance(Character atacante, Character oponente){
        int distancia = calcularDistancia(atacante, oponente);
        double alcanceMax = atacante.getCasa().getAlcance();
        
        return distancia <= alcanceMax;
    }

    public double ataca(Character oponente){ 
        if(!this.isVivo()){
            System.out.println(this.nome + " Morreu. Impossivel atacar.");
            return 0;
        }

        if(!oponente.isVivo()){
            System.out.println(oponente.getNome() + " já esta morto.");
            return 0;
        }

        if(!this.calcularAlcance(this, oponente)){
            System.out.println(oponente.getNome() + " está fora do alcance permitido. Ataque indisponivel.");
            return 0;
        }

        double dano = this.calcularDano(oponente);
        oponente.receberDano(dano);

        System.out.printf("%s atacou %s e causou %.1f de dano !%n",
                this.nome, oponente.getNome(), dano);

        if(!oponente.isVivo()){
            System.out.println(oponente.getNome() + " foi derrotado!");
        }
        
        return dano;
    }

    // Getters
    public int getLinha() {
        return linha;
    }

    public void setLinha(int linha) {
        this.linha = linha;
    }

    public int getColuna() {
        return coluna;
    }

    public void setColuna(int coluna) {
        this.coluna = coluna;
    }
    public String getNome() {
        return nome;
    }

    public House getCasa() {
        return casa;
    }

    public int getVidaAtual() {
        return vidaAtual;
    }

    public boolean isVivo() {
        return vivo;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - Vida: %d/%d",
                nome, casa.name(), vidaAtual, casa.getVidaMaxima());
    }
}
