package br.ufjf.dcc025;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

import br.ufjf.dcc025.game.Tabuleiro;
import br.ufjf.dcc025.game.TurnManager;
import br.ufjf.dcc025.entities.Character;
import br.ufjf.dcc025.enums.House;
import br.ufjf.dcc025.entities.*;

public class Main {
    private static Scanner teclado = new Scanner(System.in);
    private static Random random = new Random();

    public static void main(String[] args) {
        
        System.out.println("=== INICIALIZANDO O JOGO DOS TRONOS ===");
        
        boolean jogarNovamente;
        do {
            String modoDeJogo = escolherModoDeJogo();
            Tabuleiro tabuleiro = new Tabuleiro();

            List<Character> time1 = criarTime(1, false); // Time 1 é sempre humano
            List<Character> time2 = criarTime(2, modoDeJogo.equals("HVB"));

            posicionarTimes(tabuleiro, time1, time2);

            TurnManager gameManager = new TurnManager(time1, time2, tabuleiro, teclado, modoDeJogo);
            gameManager.loopTurnos();

            System.out.println("Deseja jogar novamente? (s/n)");
            jogarNovamente = teclado.nextLine().equalsIgnoreCase("s");

        } while (jogarNovamente);

        System.out.println("Obrigado por jogar!");
        teclado.close();
    }

    private static String escolherModoDeJogo() {
        while (true) {
            System.out.println("Escolha o modo de jogo:");
            System.out.println("1. Humano vs. Humano (HVH)");
            System.out.println("2. Humano vs. Bot (HVB)");
            String escolha = teclado.nextLine();
            if (escolha.equals("1")) return "HVH";
            if (escolha.equals("2")) return "HVB";
            System.out.println("Opção inválida.");
        }
    }

    private static List<Character> criarTime(int numTime, boolean isBot) {
        List<Character> time = new ArrayList<>();
        System.out.println("\n--- Configuração do Time " + numTime + (isBot ? " (Bot)" : " (Humano)") + " ---");

        for (int i = 0; i < 3; i++) {
            if (isBot) {
                House casaBot = House.values()[random.nextInt(House.values().length)];
                String nomeBot = casaBot.name() + " Bot " + (i + 1);
                time.add(criarPersonagem(casaBot, nomeBot));
                System.out.println(nomeBot + " (Casa " + casaBot.name() + ") foi escolhido.");
            } else {
                System.out.print("Digite o nome do Personagem " + (i + 1) + ": ");
                String nome = teclado.nextLine();
                House casa = escolherCasa();
                time.add(criarPersonagem(casa, nome));
            }
        }
        return time;
    }

    private static House escolherCasa() {
        while (true) {
            System.out.println("Escolha a Casa:");
            for (int i = 0; i < House.values().length; i++) {
                System.out.println((i + 1) + ". " + House.values()[i].name());
            }
            try {
                int escolha = Integer.parseInt(teclado.nextLine());
                if (escolha >= 1 && escolha <= House.values().length) {
                    return House.values()[escolha - 1];
                }
            } catch (NumberFormatException e) {
            }
            System.out.println("Escolha inválida.");
        }
    }

    private static Character criarPersonagem(House casa, String nome) {
        switch (casa) {
            case STARK: return new Stark(nome);
            case LANNISTER: return new Lannister(nome);
            case TARGARYEN: return new Targaryen(nome);
            default:
                throw new IllegalArgumentException("Casa desconhecida");
        }
    }
    
    private static void posicionarTimes(Tabuleiro tabuleiro, List<Character> time1, List<Character> time2) {
        System.out.println("\nPosicionando Exércitos...");
        tabuleiro.posicionaPerson(time1.toArray(new Character[0]), "esquerdo");
        tabuleiro.posicionaPerson(time2.toArray(new Character[0]), "direito");
        
        System.out.println("\nPosicionamento inicial:");
        tabuleiro.exibirTabuleiro();
    }
}