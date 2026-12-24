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
    public void addTransactionAll(List<Transaction> transactionList)
    {
        for(Transaction transaction : transactionList)
        {
            if(transaction == null)continue;

            this.transactionList.add(transaction);
        }
    }
    public boolean updateTransaction(int id,Transaction updateTransaction)
    {
        int i = 0;
        for(Transaction transaction : getTransactionList())
        {
            if(transaction.getId() == id)
            {
                transactionList.set(i,updateTransaction);
                return true;
            }
            i++;
        }
        return false;
    }

    public boolean deleateTransaction(int id)
    {
        int i = 0;
        for(Transaction transaction : getTransactionList())
        {
            if(transaction.getId() == id)
            {
                transactionList.remove(i);
                return true;
            }
            i++;
        }
        return false;
    }
    public List<Transaction> getTransactionList() {
        return transactionList;
    }

    public List<Transaction> getNowMouth(int year,int mouth)
    {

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
