package ucs;

import java.io.*;
import java.util.*;

public class Graphe {

    private final Map<String, List<Edge>> adjacence = new LinkedHashMap<>();
    private final Map<String, double[]>   positions  = new HashMap<>();

    // ── Ajout de nœuds et arêtes ──────────────────────────────────────────

    public void ajouterVille(String ville) {
        adjacence.putIfAbsent(ville, new ArrayList<>());
    }

    public void ajouterArete(String source, String destination, double poids) {
        ajouterVille(source);
        ajouterVille(destination);
        adjacence.get(source).add(new Edge(source, destination, poids));
        adjacence.get(destination).add(new Edge(destination, source, poids));
    }

    public List<Edge>   getVoisins(String ville) {
        return adjacence.getOrDefault(ville, Collections.emptyList());
    }

    public Set<String>  getVilles() { return adjacence.keySet(); }

    // ── Chargement CSV ────────────────────────────────────────────────────

    public void chargerPositions(String fichier) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(fichier))) {
            String line;
            br.readLine(); // ← sauter la ligne d'en-tête
            while ((line = br.readLine()) != null) {
                String[] p = line.split(","); // ← virgule au lieu de ;
                if (p.length >= 3)
                    positions.put(p[0].trim(),
                        new double[]{Double.parseDouble(p[1].trim()),
                                     Double.parseDouble(p[2].trim())});
            }
        }
    }

    public void chargerAretes(String fichier) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(fichier))) {
            String line;
            br.readLine(); // ← sauter la ligne d'en-tête "from,to,distance"
            while ((line = br.readLine()) != null) {
                String[] p = line.split(","); // ← virgule au lieu de ;
                if (p.length >= 3)
                    ajouterArete(p[0].trim(), p[1].trim(),
                                 Double.parseDouble(p[2].trim()));
            }
        }
    }
    // ── Heuristique Haversine (distance GPS réelle) ───────────────────────

    public HeuristicProvider haversineProvider(String destination) {
        double[] dest = positions.get(destination);
        if (dest == null) return v -> 0.0;
        return ville -> {
            double[] pos = positions.get(ville);
            if (pos == null) return 0.0;
            return haversine(pos[0], pos[1], dest[0], dest[1]);
        };
    }

    private static double haversine(double lat1, double lon1,
                                    double lat2, double lon2) {
        final double R = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat/2) * Math.sin(dLat/2)
                 + Math.cos(Math.toRadians(lat1))
                 * Math.cos(Math.toRadians(lat2))
                 * Math.sin(dLon/2) * Math.sin(dLon/2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    }

    // ── Graphe du TP (données statiques) ─────────────────────────────────

    public static Graphe creerGrapheTP() {
        Graphe g = new Graphe();
        g.ajouterArete("Tunis",    "Sousse",   140);
        g.ajouterArete("Tunis",    "Kairouan", 160);
        g.ajouterArete("Sousse",   "Sfax",     130);
        g.ajouterArete("Sousse",   "Kairouan",  57);
        g.ajouterArete("Kairouan", "Sfax",     130);
        g.ajouterArete("Kairouan", "Gafsa",    190);
        g.ajouterArete("Sfax",     "Gafsa",    160);
        g.ajouterArete("Sfax",     "Tozeur",   275);
        g.ajouterArete("Gafsa",    "Tozeur",    95);
        return g;
    }

    // ── Graphe étendu Q4 (+ Gabès + El Kef) ──────────────────────────────

    public static Graphe creerGrapheExtension() {
        Graphe g = creerGrapheTP();
        g.ajouterArete("Sfax",  "Gabes",  90);
        g.ajouterArete("Gabes", "Tozeur", 180);
        g.ajouterArete("Tunis", "ElKef",  175);
        g.ajouterArete("ElKef", "Kairouan", 120);
        g.ajouterArete("ElKef", "Gafsa",  190);
        return g;
    }
}