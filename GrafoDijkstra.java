import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import javax.swing.*;

public class GrafoDijkstra {
    // Na matriz, zero indica ausência de aresta.
    static final int[][] DISTANCIAS = {
        {0, 18, 32, 0, 0, 0},
        {18, 0, 28, 12, 0, 0},
        {32, 28, 0, 17, 4, 17},
        {0, 12, 17, 0, 0, 32},
        {0, 0, 4, 0, 0, 11},
        {0, 0, 17, 32, 11, 0}
    };

    static List<Integer> dijkstra(int[][] matriz, int inicio, int fim) {
        int n = matriz.length;
        validarVertices(n, inicio, fim);

        long[] dist = new long[n];
        int[] anterior = new int[n];
        boolean[] visitado = new boolean[n];
        Arrays.fill(dist, Long.MAX_VALUE);
        Arrays.fill(anterior, -1);
        dist[inicio] = 0;

        for (int i = 0; i < n; i++) {
            int atual = -1;
            for (int j = 0; j < n; j++) {
                if (!visitado[j] && dist[j] != Long.MAX_VALUE
                        && (atual == -1 || dist[j] < dist[atual])) {
                    atual = j;
                }
            }
            if (atual == -1 || atual == fim) break;
            visitado[atual] = true;

            for (int vizinho = 0; vizinho < n; vizinho++) {
                int peso = matriz[atual][vizinho];
                if (peso > 0 && !visitado[vizinho] && dist[atual] + peso < dist[vizinho]) {
                    dist[vizinho] = dist[atual] + peso;
                    anterior[vizinho] = atual;
                }
            }
        }

        List<Integer> caminho = new ArrayList<>();
        if (dist[fim] == Long.MAX_VALUE) return caminho;
        for (int v = fim; v != -1; v = anterior[v]) caminho.add(v);
        Collections.reverse(caminho);
        return caminho;
    }

    public static void main(String[] args) {
        boolean terminal = args.length > 0 && args[0].equals("--terminal");
        int base = terminal ? 1 : 0;
        int inicio = 0, fim = 4;
        try {
            if (args.length == base + 2) {
                inicio = Integer.parseInt(args[base]);
                fim = Integer.parseInt(args[base + 1]);
                validarVertices(DISTANCIAS.length, inicio, fim);
            } else if (args.length != base) throw new IllegalArgumentException();
        } catch (IllegalArgumentException erro) {
            System.err.println("Uso: java GrafoDijkstra.java [--terminal] [origem destino] (0 a 5)");
            return;
        }

        List<Integer> caminho = dijkstra(DISTANCIAS, inicio, fim);
        if (caminho.isEmpty()) {
            System.out.println("Não existe caminho entre os nós.");
            return;
        }
        System.out.println("Caminho mínimo: " + caminho);
        long total = 0;
        for (int k = 1; k < caminho.size(); k++) {
            int a = caminho.get(k - 1), b = caminho.get(k);
            total += DISTANCIAS[a][b];
            System.out.println(a + " -> " + b + " | Distância: " + DISTANCIAS[a][b]);
        }
        System.out.println("Distância total: " + total);
        if (terminal || GraphicsEnvironment.isHeadless()) return;
        SwingUtilities.invokeLater(() -> {
            JFrame janela = new JFrame("Dijkstra — caminho mínimo");
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            janela.add(new PainelGrafo(caminho));
            janela.pack();
            janela.setLocationRelativeTo(null);
            janela.setVisible(true);
        });
    }

    private static void validarVertices(int n, int a, int b) {
        if (a < 0 || b < 0 || a >= n || b >= n)
            throw new IllegalArgumentException();
    }

    static class PainelGrafo extends JPanel {
        final List<Integer> caminho;
        final int[] x = {65, 205, 300, 460, 480, 675};
        final int[] y = {225, 95, 350, 95, 350, 225};

        PainelGrafo(List<Integer> caminho) {
            this.caminho = caminho;
            setPreferredSize(new Dimension(740, 420));
            setBackground(Color.WHITE);
        }

        boolean destaque(int a, int b) {
            for (int i = 1; i < caminho.size(); i++) {
                int u = caminho.get(i - 1), v = caminho.get(i);
                if ((a == u && b == v) || (a == v && b == u)) return true;
            }
            return false;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D p = (Graphics2D) g.create();
            p.scale(getWidth() / 740.0, getHeight() / 420.0);
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color azul = new Color(24, 52, 84), vermelho = new Color(186, 42, 58);
            p.setFont(new Font("SansSerif", Font.BOLD, 16));
            p.setColor(vermelho);
            p.drawString("Caminho mínimo: " + caminho, 24, 32);
            for (int i = 0; i < x.length; i++) {
                for (int j = i + 1; j < x.length; j++) {
                    if (DISTANCIAS[i][j] == 0) continue;
                    boolean rota = destaque(i, j);
                    p.setColor(rota ? vermelho : Color.GRAY);
                    p.setStroke(new BasicStroke(rota ? 4 : 1.5f));
                    p.drawLine(x[i], y[i], x[j], y[j]);
                    int mx = (x[i]+x[j])/2, my = (y[i]+y[j])/2;
                    p.setColor(Color.WHITE);
                    p.fillRect(mx-14, my-11, 28, 22);
                    p.setColor(rota ? vermelho : azul);
                    String peso = String.valueOf(DISTANCIAS[i][j]);
                    p.drawString(peso, mx-p.getFontMetrics().stringWidth(peso)/2, my+6);
                }
            }
            for (int i = 0; i < x.length; i++) {
                p.setColor(caminho.contains(i) ? vermelho : azul);
                p.fillOval(x[i]-20, y[i]-20, 40, 40);
                p.setColor(Color.WHITE);
                p.drawString(String.valueOf(i), x[i]-5, y[i]+6);
            }
            p.dispose();
        }
    }
}
