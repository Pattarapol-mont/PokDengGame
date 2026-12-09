package model;

public interface Actionable {
    void hit(Card card);
    void stay();
    void surrender();
}
