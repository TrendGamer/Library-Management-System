package library.model;

public enum LoanStatus {
    ON_LOAN("On loan"), RETURNED("Returned"), OVERDUE("Overdue");
    private final String label;
    LoanStatus(String label) { this.label = label; }
    public boolean isOpen() { return this != RETURNED; }
    @Override public String toString() { return label; }
}
