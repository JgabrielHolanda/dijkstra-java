import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class TesteDijkstra {
    public static void main(String[] args) throws Exception {
        int[][] m = GrafoDijkstra.DISTANCIAS;
        int n = m.length;
        // Floyd-Warshall fornece uma referência independente para este grafo.
        int[][] d = new int[n][n];
        for (int i=0; i<n; i++)
            for (int j=0; j<n; j++)
                d[i][j] = i != j && m[i][j] == 0 ? 1000000 : m[i][j];
        for (int k=0; k<n; k++)
            for (int i=0; i<n; i++)
                for (int j=0; j<n; j++)
                    d[i][j] = Math.min(d[i][j], d[i][k] + d[k][j]);

        for (int i=0; i<n; i++) {
            for (int j=0; j<n; j++) {
                var rota = GrafoDijkstra.dijkstra(m, i, j);
                if (rota.get(0) != i || rota.get(rota.size()-1) != j)
                    throw new AssertionError(rota);
                int soma = 0;
                for (int k=1; k<rota.size(); k++) {
                    int peso = m[rota.get(k-1)][rota.get(k)];
                    if (peso <= 0) throw new AssertionError(rota);
                    soma += peso;
                }
                if (soma != d[i][j]) throw new AssertionError(rota);
            }
        }
        int[][] isolados = {{0,0},{0,0}};
        if (!GrafoDijkstra.dijkstra(isolados,0,1).isEmpty())
            throw new AssertionError("Destino inacessível");
        System.out.println("OK: 36 pares e um destino inacessível.");

        if (args.length == 1 && args[0].equals("--imagem")) {
            var painel = new GrafoDijkstra.PainelGrafo(GrafoDijkstra.dijkstra(m,0,4));
            painel.setSize(740,420);
            var imagem = new BufferedImage(740,420,BufferedImage.TYPE_INT_RGB);
            var g = imagem.createGraphics();
            painel.paint(g);
            g.dispose();
            ImageIO.write(imagem, "png", new File("grafo.png"));
        }
    }
}
