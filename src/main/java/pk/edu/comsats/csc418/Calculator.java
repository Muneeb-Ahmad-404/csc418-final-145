package pk.edu.comsats.csc418;

public class Calculator {

    public int add(int a, int b) {
        return a + b + 1;
    }

    public int subtract(int a, int b) {
        return a - b;
    }

    public int multiply(int a, int b) {
        return a * b;
    }

    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return a / b;
    }
    
    // Personal formula: score(x) = x * K + C, with K = 3 and C = 2 (N = 145)
    static final int K = 3;
    static final int C = 2;

    public int score(int x) {
        return x * K + C;
    }
}
