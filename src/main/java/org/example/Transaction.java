package org.example;

public class Transaction {
    private  int id;
    private boolean isIncome;
    private int amount;
    private String memo;
    private int year;
    private int month;
    private int day;


    public Transaction(int id,boolean isIncome,int amount,String memo,String date)
    {
        this.id = id;
        this.isIncome = isIncome;
        this.amount = amount;
        this.memo = memo;

        String[] splitDate = date.split("-");
        this.year = Integer.parseInt(splitDate[0]);
        this.month = Integer.parseInt(splitDate[1]);
        this.day = Integer.parseInt(splitDate[2]);

    }

    public void setId(int id)
    {
        this.id = id;
    }
    public void setIncome(boolean income) {
        isIncome = income;
    }
    public void setAmount(int amount) {
        this.amount = amount;
    }

    public void setDate(String date) {
        String[] splitDate = date.split(",");
        this.year = Integer.parseInt(splitDate[0]);
        this.month = Integer.parseInt(splitDate[1]);
        this.day = Integer.parseInt(splitDate[2]);
    }

    public void setMemo(String memo) {
        this.memo = memo;
    }

    @Override
    public String toString() {
        if(isIncome) return "収入 : " + "+" + amount + "円 " + "メモ : " + memo + " 日付 : " + year + " / " + month + " / " + day;
        else return "支出 : " + "-" + amount + "円 " + "メモ : " + memo + "　日付 : " + year + " / " + month + " / " + day;
    }

    public int getId(){return id;}
    public boolean isIncome() {
        return isIncome;
    }
    public int getAmount() {
        return amount;
    }

    public int getYear() {
        return year;
    }

    public int getMonth() {
        return month;
    }

    public int getDay() {
        return day;
    }

    public String getMemo() {
        return memo;
    }
}