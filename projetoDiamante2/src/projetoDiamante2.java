import java.util.*;
import java.util.stream.Collectors;

public class projetoDiamante2 {

    static class Time {
        String nome;
        int pontos;
        int vitorias;
        int empates;
        int derrotas;
        int golsPro;
        int golsContra;

        public Time(String nome) {
            this.nome = nome;
        }

        int saldoGols() {
            return golsPro - golsContra;
        }

        String categoria() {
            int faixa = 0;

            if (pontos >= 20)
                faixa = 1;
            else if (pontos >= 14)
                faixa = 2;
            else if (pontos >= 8)
                faixa = 3;
            else if (pontos >= 4)
                faixa = 4;
            else
                faixa = 5;

            return switch (faixa) {
                case 1 -> "LÍDER";
                case 2 -> "G4";
                case 3 -> "MEIO TABELA";
                case 4 -> "ALERTA";
                default -> "REBAIXAMENTO";
            };
        }
    }

    public static void main(String[] args) {

        String[] partidas = {
                "Flamengo:3:1:Palmeiras",
                "Corinthians:0:0:São Paulo",
                "Atletico-MG:2:2:Fluminense",
                "Palmeiras:1:0:Corinthians",
                "São Paulo:3:2:Flamengo",
                "Fluminense:0:1:Atletico-MG",
                "Flamengo:2:0:Corinthians",
                "Palmeiras:4:1:Fluminense",
                "São Paulo:0:0:Atletico-MG",
                "Corinthians:1:3:Fluminense",
                "Atletico-MG:0:2:Flamengo",
                "Fluminense:1:1:São Paulo"
        };

        Map<String, Time> tabela = new HashMap<>();

        for (String linha : partidas) {
            String[] dados = parsearPartida(linha);

            if (dados == null)
                continue;

            String casa = dados[0];
            int golsCasa = Integer.parseInt(dados[1]);
            int golsFora = Integer.parseInt(dados[2]);
            String fora = dados[3];

            tabela.putIfAbsent(casa, new Time(casa));
            tabela.putIfAbsent(fora, new Time(fora));

            Time timeCasa = tabela.get(casa);
            Time timeFora = tabela.get(fora);

            timeCasa.golsPro += golsCasa;
            timeCasa.golsContra += golsFora;

            timeFora.golsPro += golsFora;
            timeFora.golsContra += golsCasa;

            if (golsCasa > golsFora) {
                timeCasa.pontos += 3;
                timeCasa.vitorias++;
                timeFora.derrotas++;
            } else if (golsCasa < golsFora) {
                timeFora.pontos += 3;
                timeFora.vitorias++;
                timeCasa.derrotas++;
            } else {
                timeCasa.pontos++;
                timeFora.pontos++;
                timeCasa.empates++;
                timeFora.empates++;
            }
        }

        int contador = 1;
        while (contador <= tabela.size()) {
            contador++;
        }

        List<Time> classificados = tabela.values().stream()
                .sorted(Comparator.comparingInt((Time t) -> t.pontos).reversed()
                        .thenComparingInt(Time::saldoGols).reversed())
                .collect(Collectors.toList());

        System.out.println("=== ANÁLISES ===");

        tabela.values().stream()
                .max(Comparator.comparingInt(t -> t.golsPro))
                .ifPresent(t -> System.out.println("Mais gols marcados: " + t.nome + " (" + t.golsPro + ")"));

        double media = Arrays.stream(partidas)
                .mapToInt(l -> {
                    String[] p = l.split(":");
                    return Integer.parseInt(p[1]) + Integer.parseInt(p[2]);
                })
                .average()
                .orElse(0);

        System.out.printf("Média de gols por partida: %.2f%n", media);

        List<String> rebaixamento = tabela.values().stream()
                .filter(t -> t.pontos < 4)
                .map(t -> t.nome)
                .collect(Collectors.toList());

        System.out.println("Zona de rebaixamento: " + rebaixamento);

        System.out.println("\n=== CAMPEONATO BRASILEIRO 2026 ===");
        System.out.println("POS | TIME           | PTS | V | E | D | SG | CATEGORIA");
        System.out.println("--------------------------------------------------------");

        int pos = 1;
        for (Time t : classificados) {
            System.out.println(String.format(
                    "%3d | %-14s | %3d | %1d | %1d | %1d | %3s | %-15s",
                    pos++,
                    t.nome,
                    t.pontos,
                    t.vitorias,
                    t.empates,
                    t.derrotas,
                    (t.saldoGols() > 0 ? "+" : "") + t.saldoGols(),
                    t.categoria()));
        }
    }

    public static String[] parsearPartida(String linha) {
        String[] partes = linha.split(":");

        if (partes.length != 4) {
            System.out.println("[ERRO] Linha inválida: " + linha);
            return null;
        }

        for (int i = 0; i < partes.length; i++) {
            partes[i] = partes[i].trim();
        }

        partes[0] = partes[0].toUpperCase();
        partes[3] = partes[3].toUpperCase();

        return partes;
    }
}