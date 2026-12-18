package org.example;

import java.util.ArrayList;
import java.util.List;

public class TransactionRepository {
    List<Transaction> transactionList = new ArrayList<>();

    public void addTransaction(Transaction transaction)
    {
        transactionList.add(transaction);
    }

    public List<Transaction> getTransactionList() {
        return transactionList;
    }
}
