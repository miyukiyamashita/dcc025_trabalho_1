package br.ufjf.dcc025.game;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import br.ufjf.dcc025.entities.Character;

public class TurnManager {
    private List<Character> time1;
    private List<Character> time2;
    private Tabuleiro tabuleiro;
    private Scanner teclado;
    private String modoDeJogo;
    private int numTurno = 1;
    private int jogadorAtual = 1;

    private List<RegistroAcao> historicoDeAcoes;

    public TurnManager(List<Character> time1, List<Character> time2, Tabuleiro tabuleiro, Scanner teclado, String modoDeJogo) {
        this.time1 = time1;
        this.time2 = time2;
        this.tabuleiro = tabuleiro;
        this.teclado = teclado;
        this.modoDeJogo = modoDeJogo;
        this.historicoDeAcoes = new ArrayList<>();
    }

    public void loopTurnos() {
        while (jogoContinua()) {
            System.out.println("---");
            System.out.printf("RODADA: %d - Vez do Time %d\n", numTurno, jogadorAtual);
            
            List<Character> timeAtacante = (jogadorAtual == 1) ? time1 : time2;
            List<Character> timeDefensor = (jogadorAtual == 1) ? time2 : time1;

            boolean isBotTurn = (modoDeJogo.equals("HVB") && jogadorAtual == 2);

            Turno turno = new Turno(timeAtacante, timeDefensor, tabuleiro, teclado, isBotTurn);
            RegistroAcao acao = turno.executarTurno();
            
            historicoDeAcoes.add(acao);

            limparMortos();

            jogadorAtual = (jogadorAtual == 1) ? 2 : 1;
            if (jogadorAtual == 1) {
                numTurno++;
            }
        }

        declararVencedor();
        
        oferecerReplay();
    }

    public boolean jogoContinua() {
        boolean time1Vivo = time1.stream().anyMatch(Character::isVivo);
        boolean time2Vivo = time2.stream().anyMatch(Character::isVivo);
        return time1Vivo && time2Vivo;
    }

    private void limparMortos() {
        time1.stream().filter(p -> !p.isVivo()).forEach(tabuleiro::removerPersonagem);
        time2.stream().filter(p -> !p.isVivo()).forEach(tabuleiro::removerPersonagem);
    }

    private void declararVencedor() {
        boolean time1Vivo = time1.stream().anyMatch(Character::isVivo);
        if (time1Vivo) {
            System.out.println("FIM DE JOGO! O Time 1 venceu!");
        } else {
            System.out.println("FIM DE JOGO! O Time 2 venceu!");
        }
    }

    private void oferecerReplay() {
        System.out.println("Deseja ver o Replay da partida? (s/n)");
        if (teclado.nextLine().equalsIgnoreCase("s")) {
            System.out.println("\n=== REPLAY DA PARTIDA ===");
            int rodada = 1;
            for (int i = 0; i < historicoDeAcoes.size(); i++) {
                if(i % 2 == 0) {
                    System.out.printf("\n--- Rodada %d ---\n", rodada++);
                }
                System.out.println(historicoDeAcoes.get(i).toString());
            }
            System.out.println("=== FIM DO REPLAY ===");
        }
    }
}
