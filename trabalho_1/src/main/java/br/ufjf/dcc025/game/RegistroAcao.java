package br.ufjf.dcc025.game;

public class RegistroAcao {
    private String nomePersonagem;
    private int linhaInicial, colInicial;
    private int linhaFinal, colFinal;
    private String nomeAlvo;
    private double danoCausado;
    private boolean alvoMorto;

    public RegistroAcao(br.ufjf.dcc025.entities.Character personagem) {
        this.nomePersonagem = personagem.getNome();
        this.linhaInicial = personagem.getLinha();
        this.colInicial = personagem.getColuna();
        this.linhaFinal = personagem.getLinha(); // Padrão
        this.colFinal = personagem.getColuna(); // Padrão
    }

    public void registrarMovimento(int novaLinha, int novaColuna) {
        this.linhaFinal = novaLinha;
        this.colFinal = novaColuna;
    }

    public void registrarAtaque(br.ufjf.dcc025.entities.Character alvo, double dano) {
        this.nomeAlvo = alvo.getNome();
        this.danoCausado = dano;
        this.alvoMorto = !alvo.isVivo();
    }

    @Override
    public String toString() {
        String log = String.format("* %s começou em [%d, %d]", nomePersonagem, linhaInicial, colInicial);
        
        if (linhaInicial != linhaFinal || colInicial != colFinal) {
            log += String.format(" e moveu para [%d, %d]", linhaFinal, colFinal);
        }

        if (nomeAlvo != null) {
            log += String.format(".\n  - Atacou %s causando %.1f de dano.", nomeAlvo, danoCausado);
            if (alvoMorto) {
                log += " (DERROTADO)";
            }
        } else {
            log += ".\n  - Não atacou.";
        }
        return log;
    }
}
