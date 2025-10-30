package br.ufjf.dcc025.game;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;
import br.ufjf.dcc025.entities.Character;


public class Turno {
    private List<Character> timeAtacante;
    private List<Character> timeDefensor;
    private Tabuleiro tabuleiro;
    private Scanner teclado;
    private boolean isBot;

    public Turno(List<Character> timeAtacante, List<Character> timeDefensor, 
                 Tabuleiro tabuleiro, Scanner teclado, boolean isBot) {
        this.timeAtacante = timeAtacante;
        this.timeDefensor = timeDefensor;
        this.tabuleiro = tabuleiro;
        this.teclado = teclado;
        this.isBot = isBot;
    }

    public RegistroAcao executarTurno() {
        if (isBot) {
            return executarTurnoBot();
        } else {
            return executarTurnoHumano();
        }
    }

    private RegistroAcao executarTurnoHumano() {
        tabuleiro.exibirTabuleiro();

        Character personagem = escolherPersonagem();
        System.out.println("Turno de: " + personagem.toString());

        RegistroAcao acao = new RegistroAcao(personagem);

        realizarMovimento(personagem, acao);
        tabuleiro.exibirTabuleiro();

        realizarAtaque(personagem, acao);
        tabuleiro.exibirTabuleiro();

        System.out.println("Fim da vez do " + personagem.getNome());
        return acao;
    }

    private Character escolherPersonagem() {
        List<Character> vivos = timeAtacante.stream()
                                  .filter(Character::isVivo)
                                  .collect(Collectors.toList());
        
        while (true) {
            System.out.println("Escolha o personagem para agir:");
            for (int i = 0; i < vivos.size(); i++) {
                System.out.printf("%d. %s\n", (i + 1), vivos.get(i).toString());
            }
            try {
                int escolha = Integer.parseInt(teclado.nextLine());
                if (escolha >= 1 && escolha <= vivos.size()) {
                    return vivos.get(escolha - 1);
                }
            } catch (NumberFormatException e) {

            }
            System.out.println("Escolha inválida.");
        }
    }

    private void realizarMovimento(Character personagem, RegistroAcao acao) {
        while (true) {
            System.out.println("Fase de Movimento (W=Cima, S=Baixo, A=Esquerda, D=Direita) ou 'P' para pular:");
            String move = teclado.nextLine().toUpperCase();

            if (move.equals("P")) {
                System.out.println(personagem.getNome() + " decidiu não mover.");
                return;
            }

            int lAtual = personagem.getLinha();
            int cAtual = personagem.getColuna();
            int novaLinha = lAtual;
            int novaColuna = cAtual;

            switch (move) {
                case "W": novaLinha--; break;
                case "S": novaLinha++; break;
                case "A": novaColuna--; break;
                case "D": novaColuna++; break;
                default:
                    System.out.println("Direção inválida. Use W, A, S, D ou P.");
                    continue;
            }

            if (tabuleiro.moverPersonagem(personagem, novaLinha, novaColuna)) {
                acao.registrarMovimento(novaLinha, novaColuna);
                return;
            } else {
                System.out.println("Tente outra direção.");
            }
        }
    }

    private void realizarAtaque(Character personagem, RegistroAcao acao) {
        System.out.println("Fase de Ataque.");

        List<Character> alvosNoAlcance = timeDefensor.stream()
            .filter(Character::isVivo)
            .filter(alvo -> personagem.calcularAlcance(personagem, alvo))
            .collect(Collectors.toList());

        Character alvoEscolhido = null;

        if (alvosNoAlcance.isEmpty()) {
            System.out.println("Nenhum inimigo no alcance. Ataque pulado.");
            return;
        } 
        
        if (alvosNoAlcance.size() == 1) {
            alvoEscolhido = alvosNoAlcance.get(0);
            System.out.println(alvoEscolhido.getNome() + " é o único alvo no alcance. Atacando automaticamente.");
        } else {
            System.out.println("Alvos no alcance:");
            for (int i = 0; i < alvosNoAlcance.size(); i++) {
                System.out.printf("%d. %s\n", (i + 1), alvosNoAlcance.get(i).toString());
            }
            while (alvoEscolhido == null) {
                System.out.print("Escolha o alvo para atacar (ou 0 para pular): ");
                try {
                    int escolha = Integer.parseInt(teclado.nextLine());
                    if (escolha == 0) return;
                    if (escolha >= 1 && escolha <= alvosNoAlcance.size()) {
                        alvoEscolhido = alvosNoAlcance.get(escolha - 1);
                    } else {
                        System.out.println("Escolha inválida.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("Entrada inválida.");
                }
            }
        }

        double dano = personagem.ataca(alvoEscolhido);
        acao.registrarAtaque(alvoEscolhido, dano);

        if (!alvoEscolhido.isVivo()) {
            tabuleiro.removerPersonagem(alvoEscolhido);
        }
    }

    private RegistroAcao executarTurnoBot() {
        System.out.println("Bot está pensando...");

        Character botPersonagem = timeAtacante.stream()
                                  .filter(Character::isVivo)
                                  .findFirst()
                                  .orElse(null);

        if (botPersonagem == null) return new RegistroAcao(null);

        RegistroAcao acao = new RegistroAcao(botPersonagem);

        Character alvo = null;
        int menorDistancia = Integer.MAX_VALUE;

        for (Character inimigo : timeDefensor) {
            if (inimigo.isVivo()) {
                int dist = botPersonagem.calcularDistancia(botPersonagem, inimigo);
                if (dist < menorDistancia) {
                    menorDistancia = dist;
                    alvo = inimigo;
                }
            }
        }

        if (alvo == null) {
            System.out.println("Bot não encontrou alvos.");
            return acao;
        }

        if (!botPersonagem.calcularAlcance(botPersonagem, alvo)) {
            System.out.println(botPersonagem.getNome() + " está se movendo em direção a " + alvo.getNome());
            
            int botL = botPersonagem.getLinha();
            int botC = botPersonagem.getColuna();
            int alvoL = alvo.getLinha();
            int alvoC = alvo.getColuna();

            if (alvoL < botL) botL--;
            else if (alvoL > botL) botL++;
            if (alvoC < botC) botC--;
            else if (alvoC > botC) botC++;

            if (tabuleiro.moverPersonagem(botPersonagem, botL, botC)) {
                acao.registrarMovimento(botL, botC);
            } else {
                System.out.println(botPersonagem.getNome() + " falhou ao se mover.");
            }
        }
        
        if (botPersonagem.calcularAlcance(botPersonagem, alvo)) {
            System.out.println("Bot ataca!");
            double dano = botPersonagem.ataca(alvo);
            acao.registrarAtaque(alvo, dano);
            if (!alvo.isVivo()) {
                tabuleiro.removerPersonagem(alvo);
            }
        } else {
            System.out.println(botPersonagem.getNome() + " está muito longe para atacar.");
        }
        
        return acao;
    }
}
