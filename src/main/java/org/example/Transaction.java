package org.example;

public class Transaction {
    private int id;
    private final boolean isIncome;
    private final int amount;
    private final String memo;
    private final int year;
    private final int month;
    private final int day;
    private final String category;

    public Transaction(int id,boolean isIncome,int amount,String memo,String date,String category)
    {
        this.id = id;
        this.isIncome = isIncome;
        this.amount = amount;
        this.memo = memo;

        String[] splitDate = date.split("-");
        this.year = Integer.parseInt(splitDate[0]);
        this.month = Integer.parseInt(splitDate[1]);
        this.day = Integer.parseInt(splitDate[2]);

        this.category = category;
    }

    public void setId(int id)
    {
        this.id = id;
    }

    @Override
    public String toString() {
        if(isIncome) return "収入 : " + "+" + amount + "円 " + "メモ : " + memo + " 日付 : " + year + " / " + month + " / " + day;
        else return "支出 : " + "-" + amount + "円 " + "メモ : " + memo + "　日付 : " + year + " / " + month + " / " + day;
    }

    public boolean isSame(Transaction other) {
        return isIncome == other.isIncome
                && amount == other.amount
                && year == other.year
                && month == other.month
                && day == other.day
                && java.util.Objects.equals(memo, other.memo);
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

    public String getCategory() {return category;}


}