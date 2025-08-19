package org.example.domains;

import java.util.List;
import java.util.Random;

public class TransferTask implements Runnable{

    private long opNr;
    private int accountNr;
    private List<Account> accounts;

    public TransferTask(long opNr, int accountNr, List<Account> accounts) {
        this.opNr = opNr;
        this.accountNr = accountNr;
        this.accounts = accounts;
    }


    @Override
    public void run() {
        Random r = new Random();
        for (long j = 0; j < opNr; ++j) {
            int accountIdGet = r.nextInt(accountNr);
            int accountIdReceive = r.nextInt(accountNr);
            if (accountIdReceive == accountIdGet) {
                --j;
                continue;
            }
            int sum = r.nextInt(25);
            accounts.get(accountIdGet).makeTransfer(accounts.get(accountIdReceive), sum);

            System.out.println("Thread: transferred from " + accountIdGet + " to " + accountIdReceive);
        }
    }
}
