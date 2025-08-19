package org.example.Model;
public final class Task implements Runnable {
    private final int start;
    private final int end;
    private final Polynomial poly1;
    private final Polynomial poly2;
    private final Polynomial result;

    public Task(int start, int end, Polynomial poly1, Polynomial poly2, Polynomial result) {
        this.start = start;
        this.end = end;
        this.poly1 = poly1;
        this.poly2 = poly2;
        this.result = result;
    }

    @Override
    public void run() {
        for (int index = start; index < end; index++) {
            if (index > result.getLength()) {
                return;
            }

            for (int j = 0; j <= index; j++) {
                if (j < poly1.getLength() && (index - j) < poly2.getLength()) {
                    int value = poly1.getCoefficients().get(j) * poly2.getCoefficients().get(index - j);
                    result.getCoefficients().set(index, result.getCoefficients().get(index) + value);
                }
            }
        }
    }
}
