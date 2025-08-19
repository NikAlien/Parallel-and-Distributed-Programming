package org.example.domains;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

import static java.lang.Thread.sleep;

public class Bank {

    public List<Account> accounts;
    public int fullBalance = NO_ACCOUNTS * 150;
    private static final int NO_THREADS = 4;
    private static final int NO_ACCOUNTS = 100;
    private static final long NO_OPERATIONS = 1000;
    private static final long NO_CHECKS = 30;
    private static final long OPERATIONS_PER_THREAD = NO_OPERATIONS/NO_THREADS;

    public Bank() {
        accounts = new ArrayList<>();
    }

    public void run() {
        createAccounts();
        Instant start = Instant.now();

        List<Thread> threads = new ArrayList<>();

        for (int i = 0; i < NO_THREADS; i++){
            Thread t = new Thread(new TransferTask(OPERATIONS_PER_THREAD, NO_ACCOUNTS, this.accounts));
            threads.add(t);
        }
        threads.forEach(Thread::start);

        for (int i = 0; i < NO_CHECKS; i++){
            Thread checkAccounts = new Thread(()->{
                fullCheck();
            });
            checkAccounts.start();
            try {
                checkAccounts.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        threads.forEach(thread -> {
            try {
                thread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        });

        fullCheck();
            System.out.print("All good");
            Instant finish = Instant.now();
            long timeElapsed = Duration.between(start, finish).toMillis();
            System.out.println("Time elapsed: " + timeElapsed + " mili-seconds");
    }

    private void createAccounts(){
        int uid = 0;
        for (int i = 0 ; i < NO_ACCOUNTS; ++i){
            accounts.add(new Account(uid++,150));
        }
    }

    public void fullCheck() {
        System.out.println("Started checking logs");
        AtomicInteger failedAccounts = new AtomicInteger();
        accounts.forEach(account -> {
            account.mutex.lock();
            if (!account.consistencyCheck()){
                failedAccounts.getAndIncrement();
            }
            account.mutex.unlock();
        });

        int sum = 0;
        accounts.forEach(account -> account.mutex.lock());
        for (Account account : accounts) {
            sum += account.currentBalance;
        }
        accounts.forEach(account -> account.mutex.unlock());
        if(failedAccounts.get() <= 0 && sum == fullBalance) {
            System.out.println("All good at check");
        }
        else
            System.out.println("Error at check");
    }

}
