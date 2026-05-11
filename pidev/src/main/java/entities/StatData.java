package entities;

public class StatData {
    private int actuel;
    private int precedent;

    public StatData(int actuel, int precedent) {
        this.actuel = actuel;
        this.precedent = precedent;
    }

    public int getActuel() { return actuel; }
    public int getPrecedent() { return precedent; }
}