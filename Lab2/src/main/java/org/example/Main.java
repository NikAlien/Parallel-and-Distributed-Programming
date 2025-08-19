package org.example;

import org.example.Runnables.Producer;
import org.example.Runnables.Consumer;

import java.util.LinkedList;
import java.util.Queue;
import java.util.Random;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Main {
    public static void main(String[] args) {
        Random r = new Random();
        int[] vectorFirst = new int[4005];
        int[] vectorSecond = new int[4005];

        for(int i = 0; i < 4000; i++) {
            vectorFirst[i] = r.nextInt(20);
            vectorSecond[i] = r.nextInt(20);
        }

        int vectorSize = vectorFirst.length;
        int queueSize = 10;


        Queue<Integer> sharedData = new LinkedList<>();
        Lock mutex = new ReentrantLock();
        Condition queueHasEmptySpace = mutex.newCondition();
        Condition queueHasValues = mutex.newCondition();


        Thread producer = new Thread(new Producer(queueSize, sharedData, mutex, queueHasEmptySpace, queueHasValues, vectorFirst, vectorSecond));
        Thread consumer = new Thread(new Consumer(sharedData, mutex, queueHasEmptySpace, queueHasValues, vectorSize));

        producer.start();
        consumer.start();

        try {
            producer.join();
            consumer.join();
        } catch(InterruptedException ie) {
            System.out.println("Main: " + ie.getMessage());
        }

        int sum = 0;
        for(int i = 0; i < vectorSize; ++i)
            sum += vectorFirst[i] * vectorSecond[i];
        System.out.println("Correct sum: " + sum);
    }
}
