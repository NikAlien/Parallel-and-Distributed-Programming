package org.example.Runnables;

import java.util.List;
import java.util.Queue;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;

public class Producer implements Runnable{
    private final int queueSize;
    private final Queue<Integer> queue;
    private final Lock mutex;
    private final Condition queueHasEmptySpace;
    private final Condition queueHasValues;
    private final int[] firstVector;
    private final int[] secondVector;

    public Producer(int queueSize, Queue<Integer> queue, Lock mutex, Condition empty, Condition values,
                    int[] firstVector, int[] secondVector) {
        this.queueSize = queueSize;
        this.queue = queue;
        this.mutex = mutex;
        this.queueHasEmptySpace = empty;
        this.queueHasValues = values;
        this.firstVector = firstVector;
        this.secondVector = secondVector;
    }

    @Override
    public void run() {
        for (int i = 0; i < firstVector.length; i++) {
            int product = firstVector[i] * secondVector[i];

            this.mutex.lock();
            try {
                while (this.queue.size() >= this.queueSize) {
                    System.out.println("Queue is full. Producer is waiting.");
                    this.queueHasEmptySpace.await();
                }
                System.out.println("Producer adds to queue --> " + product);
//                System.out.println("Size queue --> " + queue.size());
                this.queue.add(product);
                this.queueHasValues.signal();
            } catch (InterruptedException ie) {
                System.out.println("Producer: " + ie.getMessage());
            } finally {
                this.mutex.unlock();
            }

        }
    }
}
