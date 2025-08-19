package org.example;
import org.example.Model.Polynomial;
import org.example.Model.Operation;

import java.util.concurrent.ExecutionException;

public class Main {
    // Goal
    //The goal of this lab is to implement a simple but non-trivial parallel algorithm.
    //
    //Requirement
    //Perform the multiplication of 2 polynomials. Use both the regular O(n2) algorithm and the Karatsuba algorithm, and each in both the sequencial form and a parallelized form. Compare the 4 variants.
    //
    //The documentation will describe:
    //
    //the algorithms,
    //the synchronization used in the parallelized variants,
    //the performance measurements

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        // write your code here
        Polynomial p = new Polynomial(5);
        Polynomial q = new Polynomial(5);

        System.out.println("P:" + p);
        System.out.println("Q:" + q);
        System.out.println("\n");

        //Simple
        simpleSequential(p, q);
        simpleThreaded(p, q);

        //Karatsuba
        karatsubaSequential(p, q);
        karatsubaThreaded(p, q);

    }

    private static void simpleSequential(Polynomial p, Polynomial q) {
        long startTime = System.currentTimeMillis();
        Polynomial result1 = Operation.simpleSequential(p, q);
        long endTime = System.currentTimeMillis();
        System.out.println("Simple sequential multiplication of polynomials: ");
        System.out.println("Execution time: " + (endTime - startTime) + " ms\n");
    }

    private static void simpleThreaded(Polynomial p, Polynomial q) throws InterruptedException {
        long startTime = System.currentTimeMillis();
        Polynomial result2 = Operation.simpleThreaded(p, q);
        long endTime = System.currentTimeMillis();
        System.out.println("Simple parallel multiplication of polynomials: ");
        System.out.println("Execution time: " + (endTime - startTime) + " ms\n");
    }

    private static void karatsubaSequential(Polynomial p, Polynomial q) {
        long startTime = System.currentTimeMillis();
        Polynomial result3 = Operation.karatsubaSequential(p, q);
        long endTime = System.currentTimeMillis();
        System.out.println("Karatsuba sequential multiplication of polynomials: ");
        System.out.println("Execution time: " + (endTime - startTime) + " ms\n");
    }

    private static void karatsubaThreaded(Polynomial p, Polynomial q) throws ExecutionException,
            InterruptedException {
        long startTime = System.currentTimeMillis();
        Polynomial result4 = Operation.karatsubaThreaded(p, q, 1);
        long endTime = System.currentTimeMillis();
        System.out.println("Karatsuba parallel multiplication of polynomials: ");
        System.out.println("Execution time: " + (endTime - startTime) + " ms\n");
    }


}