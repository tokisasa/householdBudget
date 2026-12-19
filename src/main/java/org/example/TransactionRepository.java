package org.example;

import javafx.scene.control.Label;

import java.time.LocalDate;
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

    public List<Transaction> getNowMouth()
    {
        LocalDate today = LocalDate.now();
        int year = today.getYear();
        int mouth = today.getMonthValue();

        List<Transaction> list = new ArrayList<>();
        for(Transaction transaction : transactionList)
        {
            if(transaction.getMonth() == mouth && transaction.getYear() == year)
            {
                list.add(transaction);
            }
        }
        return list;
    }
}
