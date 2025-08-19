package org.example.Runnables;

import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;

public class Consumer implements Runnable{
    private final Queue<Integer> queue;
    private final Lock mutex;
    private final Condition queueHasEmptySpace;
    private final Condition queueHasValues;
    private final int iterations;
    private int sum;

    public Consumer(Queue<Integer> queue, Lock mutex, Condition empty, Condition values, int iterations) {
        this.queue = queue;
        this.mutex = mutex;
        this.queueHasValues = values;
        this.queueHasEmptySpace = empty;
        this.iterations = iterations;
        this.sum = 0;
    }

    @Override
    public void run() {
        for (int i = 0; i < iterations; ++i)
            this.sum += getProduct();
        System.out.println("\nFinal result is: " + sum);
    }

    public int getProduct() {
        this.mutex.lock();
        try {
            while (this.queue.isEmpty()) {
                System.out.println("The queue is empty. Consumer is waiting");
                this.queueHasValues.await();
            }
            int product = this.queue.remove();
            System.out.println("Consumer gets from queue --> " + product);
//            System.out.println("Size queue --> " + queue.size());
            this.queueHasEmptySpace.signal();
            return product;
        } catch (InterruptedException ie) {
            System.out.println("Consumer: " + ie.getMessage());
            return 0;
        } finally {
            this.mutex.unlock();
        }
    }
}
