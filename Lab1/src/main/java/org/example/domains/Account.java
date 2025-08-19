package org.example.domains;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Account {

    public int id;
    public int currentBalance;
    public Log logOfOperations;
    public int initialBalance;
    public Lock mutex;


    public Account(int uid, int balance) {
        this.id = uid;
        this.initialBalance = balance;
        this.currentBalance = balance;
        this.mutex = new ReentrantLock();
        this.logOfOperations = new Log();
    }

    public void makeTransfer(Account other, int transferMoney){
        Lock firstLock = this.id < other.id ? this.mutex : other.mutex;
        Lock secondLock = this.id < other.id ? other.mutex : this.mutex;
        firstLock.lock();
        secondLock.lock();

        if (transferMoney > currentBalance){
            firstLock.unlock();
            secondLock.unlock();
            return;
        }

        currentBalance -= transferMoney;
        other.currentBalance += transferMoney;
        long timestamp = System.currentTimeMillis();
        logTransfer(OperationType.SEND, this.id, other.id, transferMoney, timestamp);
        other.logTransfer(OperationType.RECEIVE, other.id, this.id, transferMoney, timestamp);

        firstLock.unlock();
        secondLock.unlock();

    }

    public boolean consistencyCheck() {
        int initBalance = this.initialBalance;
        for (Operation operation: this.logOfOperations.operations){
            if (operation.type==OperationType.SEND)
                initBalance-=operation.amount;
            else
                initBalance+=operation.amount;
        }
        return initBalance==this.currentBalance;
    }

    public void logTransfer(OperationType type, int src, int dest, int sum, long timestamp){
        logOfOperations.log(type,sum, src, dest, timestamp);
    }

}
