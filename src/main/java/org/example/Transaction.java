package org.example;

public class Transaction {
    private boolean isIncome;
    private int amount;
    private String memo;
    private String date;

    public Transaction(boolean isIncome,int amount,String memo,String date)
    {
        this.isIncome = isIncome;
        this.amount = amount;
        this.memo = memo;
        this.date = date;
    }

    public void setIncome(boolean income) {
        isIncome = income;
    }
    public void setAmount(int amount) {
        this.amount = amount;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    @Override
    public String toString() {
        if(isIncome) return "収入 : " + "+" + amount + "円 " + "メモ : " + memo + " 日 : " + date;
        else return "収入 : " + "-" + amount + "円 " + "メモ : " + memo + "日 : " + date;
    }

    public boolean isIncome() {
        return isIncome;
    }
    public int getAmount() {
        return amount;
    }
    public String getDate() {
        return date;
    }
    public String getMemo() {
        return memo;
    }
}