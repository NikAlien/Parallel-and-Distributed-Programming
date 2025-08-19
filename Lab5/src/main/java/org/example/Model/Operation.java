package org.example.Model;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public final class Operation {
    public static final int NR_THREADS = 7;

    public static Polynomial simpleSequential(Polynomial poly1, Polynomial poly2) {
        int sizeOfResult = poly1.getDegree() + poly2.getDegree() + 1;
        List<Integer> coefficients = new ArrayList<>();
        for (int i = 0; i < sizeOfResult; i++) {
            coefficients.add(0);
        }
        for (int i = 0; i < poly1.getCoefficients().size(); i++) {
            for (int j = 0; j < poly2.getCoefficients().size(); j++) {
                int index = i + j;
                int value = poly1.getCoefficients().get(i) * poly2.getCoefficients().get(j);
                coefficients.set(index, coefficients.get(index) + value);
            }
        }
        return new Polynomial(coefficients);
    }


    public static Polynomial simpleThreaded(Polynomial poly1, Polynomial poly2) throws InterruptedException {
        //initialize resultPoly polynomial with coefficients = 0
        int sizeOfResult = poly1.getDegree() + poly2.getDegree() + 1;
        List<Integer> coefficients = IntStream.range(0, sizeOfResult).mapToObj(i -> 0).collect(Collectors.toList());
        Polynomial resultPoly = new Polynomial(coefficients);

        ThreadPoolExecutor executor = (ThreadPoolExecutor) Executors.newFixedThreadPool(NR_THREADS);
        int step = resultPoly.getLength() / NR_THREADS;
        if (step == 0) {
            step = 1;
        }

        for (int i = 0; i < resultPoly.getLength(); i += step) {
            Task task = new Task(i, i + step, poly1, poly2, resultPoly);
            executor.execute(task);
        }

        executor.shutdown();
        executor.awaitTermination(100, TimeUnit.SECONDS);

        return resultPoly;
    }


    public static Polynomial karatsubaSequential(Polynomial poly1, Polynomial poly2) {
        if (poly1.getDegree() < 2 || poly2.getDegree() < 2) {
            return simpleSequential(poly1, poly2);
        }

        int len = Math.max(poly1.getDegree(), poly2.getDegree()) / 2;
        Polynomial lowP1 = new Polynomial(poly1.getCoefficients().subList(0, len));
        Polynomial highP1 = new Polynomial(poly1.getCoefficients().subList(len, poly1.getLength()));

        Polynomial lowP2 = new Polynomial(poly2.getCoefficients().subList(0, len));
        Polynomial highP2 = new Polynomial(poly2.getCoefficients().subList(len, poly2.getLength()));

        Polynomial z0 = karatsubaSequential(lowP1, lowP2);
        Polynomial z1 = karatsubaSequential(Polynomial.plus(lowP1, highP1), Polynomial.plus(lowP2, highP2));
        Polynomial z2 = karatsubaSequential(highP1, highP2);

        //calculate the final resultPoly
        // (z1 × 10 ^ (m2 × 2)) + ((z0 - z1 - z0) × 10 ^ m2) + z0
        Polynomial res1 = Polynomial.addZeros(z2, 2 * len);
        Polynomial res2 = Polynomial.addZeros(Polynomial.minus(Polynomial.minus(z1, z2), z0), len);
        return Polynomial.plus(Polynomial.plus(res1, res2), z0);
    }


    public static Polynomial karatsubaThreaded(Polynomial poly1, Polynomial poly2, int currentDepth) throws ExecutionException, InterruptedException {
        if (currentDepth > 4) {
            return karatsubaSequential(poly1, poly2);
        }

        if (poly1.getDegree() < 2 || poly2.getDegree() < 2) {
            return karatsubaSequential(poly1, poly2);
        }

        int len = Math.max(poly1.getDegree(), poly2.getDegree()) / 2;
        Polynomial lowP1 = new Polynomial(poly1.getCoefficients().subList(0, len));
        Polynomial highP1 = new Polynomial(poly1.getCoefficients().subList(len, poly1.getLength()));

        Polynomial lowP2 = new Polynomial(poly2.getCoefficients().subList(0, len));
        Polynomial highP2 = new Polynomial(poly2.getCoefficients().subList(len, poly2.getLength()));

        ExecutorService executor = Executors.newFixedThreadPool(3);


        Future<Polynomial> futurePoly1 = executor
                .submit(() -> karatsubaThreaded(lowP1, lowP2, currentDepth + 1));

        Future<Polynomial> futurePoly2 = executor
                .submit(() -> karatsubaThreaded(Polynomial.plus(lowP1, highP1), Polynomial
                .plus(lowP2, highP2), currentDepth + 1));

        Future<Polynomial> futurePoly3 = executor
                .submit(() -> karatsubaThreaded(highP1, highP2, currentDepth + 1));

        executor.shutdown();

        Polynomial z0 = futurePoly1.get();
        Polynomial z1 = futurePoly2.get();
        Polynomial z2 = futurePoly3.get();

        executor.awaitTermination(100, TimeUnit.SECONDS);

        //calculate the final resultPoly
        // (z1 × 10 ^ (m2 × 2)) + ((z0 - z1 - z0) × 10 ^ m2) + z0
        Polynomial r1 = Polynomial.addZeros(z2, 2 * len);
        Polynomial r2 = Polynomial.addZeros(Polynomial.minus(Polynomial.minus(z1, z2), z0), len);
        return Polynomial.plus(Polynomial.plus(r1, r2), z0);
    }


}
