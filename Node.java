package ucs;

import java.util.Objects;

/**
 * Représente un nœud dans le graphe de recherche A*.
 */
public class Node implements Comparable<Node> {

    private final String id;
    private double g;
    private double f;
    private Node parent;

    public Node(String id) {
        this.id     = id;
        this.g      = Double.MAX_VALUE;
        this.f      = Double.MAX_VALUE;
        this.parent = null;
    }

    public String getId()         { return id; }
    public double getG()          { return g; }
    public double getF()          { return f; }
    public Node   getParent()     { return parent; }

    public void setG(double g)    { this.g = g; }
    public void setF(double f)    { this.f = f; }
    public void setParent(Node p) { this.parent = p; }

    @Override
    public int compareTo(Node other) {
        return Double.compare(this.f, other.f);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Node)) return false;
        return Objects.equals(id, ((Node) o).id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return String.format("%s(g=%.0f,f=%.0f)", id, g, f);
    }
}