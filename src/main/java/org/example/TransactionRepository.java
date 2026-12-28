package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionRepository {
    
    public void addTransaction(Transaction transaction)
    {
        String sql = "INSERT INTO transactions " +
                "(isIncome, amount, memo, year, month, day, category) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try(Connection conn = DriverManager.getConnection("jdbc:sqlite:transactions.db");
            PreparedStatement ps = conn.prepareStatement(sql))
        {
            int isIncome = transaction.isIncome() ? 1 : 0;
            ps.setInt(1,isIncome);
            ps.setInt(2,transaction.getAmount());
            ps.setString(3,transaction.getMemo());
            ps.setInt(4,transaction.getYear());
            ps.setInt(5,transaction.getMonth());
            ps.setInt(6,transaction.getDay());
            ps.setString(7,transaction.getCategory());
            ps.executeUpdate();
            // 自動生成されたIDを取得
            try(Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT last_insert_rowid()"))
            {
                if(rs.next())
                {
                    transaction.setId(rs.getInt(1));
                }
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("DBの追加に失敗しました。", e);
        }
    }

    public int addTransactionAll(List<Transaction> transactionList)
    {
        List<Transaction> getTransactionsList = getTransactionList();

        int addNum = 0;
        for(Transaction transaction : transactionList)
        {
            if(transaction == null)continue;

            boolean isSame = false;
            for(Transaction e : getTransactionsList)
            {
                if(e.isSame(transaction))
                {
                    isSame = true;
                    break;
                }
            }
            if(isSame)continue;

            addTransaction(transaction);
            addNum++;
        }
        return addNum;
    }

    public void updateTransaction(int id,Transaction updateTransaction)
    {
        String sql = "UPDATE transactions SET isIncome = ?, amount = ?, " +
                "memo = ?, year = ?, month = ?, day = ?, category = ? WHERE id = ?";
        try(Connection conn = DriverManager.getConnection("jdbc:sqlite:transactions.db");
            PreparedStatement ps = conn.prepareStatement(sql))
        {
            int isIncome = updateTransaction.isIncome() ? 1 : 0;
            ps.setInt(1, isIncome);
            ps.setInt(2, updateTransaction.getAmount());
            ps.setString(3, updateTransaction.getMemo());
            ps.setInt(4, updateTransaction.getYear());
            ps.setInt(5, updateTransaction.getMonth());
            ps.setInt(6, updateTransaction.getDay());
            ps.setString(7, updateTransaction.getCategory());
            ps.setInt(8, id);
            ps.executeUpdate();
        }
        catch (SQLException e)
        {
            throw new RuntimeException("DBの追加に失敗しました。", e);
        }
    }

    public void deleteTransaction(List<Transaction> transactionList)
    {
        String sql = "DELETE FROM transactions WHERE id = ?";

        try(Connection conn = DriverManager.getConnection("jdbc:sqlite:transactions.db");
            PreparedStatement ps = conn.prepareStatement(sql))
        {
            for(Transaction transaction : transactionList)
            {
                ps.setInt(1,transaction.getId());
                ps.executeUpdate();
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("DBの追加に失敗しました。", e);
        }
    }

    public List<Transaction> getTransactionList()
    {
        ArrayList<Transaction> result = new ArrayList<>();
        String sql = "SELECT id,isIncome,amount,memo,year,month,day,category FROM transactions";

        try(Connection conn = DriverManager.getConnection("jdbc:sqlite:transactions.db");
            Statement stmt = conn.createStatement())
        {
            ResultSet rs =  stmt.executeQuery(sql);
            while(rs.next())
            {
                int id = rs.getInt("id");
                boolean isIncome = rs.getInt("isIncome") == 1;
                int amount = rs.getInt("amount");
                String memo = rs.getString("memo");
                int year = rs.getInt("year");
                int month = rs.getInt("month");
                int day = rs.getInt("day");
                String date = String.format("%04d-%02d-%02d", year, month, day);
                String category = rs.getString("category");
                result.add(new Transaction(id,isIncome,amount,memo,date,category));
            }
        }
        catch (SQLException e)
        {
            throw new RuntimeException("DBの追加に失敗しました。", e);
        }

        return result;
    }

    public List<Transaction> getTransactionsByMonth(int searchYear,int searchMonth)
    {
        ArrayList<Transaction> result = new ArrayList<>();

        String sql = "SELECT id,isIncome,amount,memo,year,month,day,category FROM transactions " +
                "WHERE year = ? AND month = ?";

        try(Connection conn = DriverManager.getConnection("jdbc:sqlite:transactions.db");
            PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1,searchYear);
            ps.setInt(2,searchMonth);

            ResultSet rs =  ps.executeQuery();
            while(rs.next())
            {
                int id = rs.getInt("id");
                boolean isIncome = rs.getInt("isIncome") == 1;
                int amount = rs.getInt("amount");
                String memo = rs.getString("memo");
                int year = rs.getInt("year");
                int month = rs.getInt("month");
                int day = rs.getInt("day");
                String date = String.format("%04d-%02d-%02d", year, month, day);
                String category = rs.getString("category");
                result.add(new Transaction(id,isIncome,amount,memo,date,category));
            }
        }
        catch (SQLException e) {
            throw new RuntimeException("DBの追加に失敗しました。", e);
        }

        return result;
    }

    //カテゴリー別の合計
    public int getTransactionsByCategoryAndMouth(int searchYear,int searchMonth,String serchCategory)
    {
        int total = 0;
        String sql = "SELECT id,isIncome,amount,memo,year,month,day,category FROM transactions " +
                "WHERE year = ? AND month = ? AND category = ?";

        try(Connection conn = DriverManager.getConnection("jdbc:sqlite:transactions.db");
            PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1,searchYear);
            ps.setInt(2,searchMonth);
            ps.setString(3,serchCategory);

            ResultSet rs =  ps.executeQuery();

            while(rs.next())
            {
                int id = rs.getInt("id");
                boolean isIncome = rs.getInt("isIncome") == 1;
                int amount = rs.getInt("amount");
                String memo = rs.getString("memo");
                int year = rs.getInt("year");
                int month = rs.getInt("month");
                int day = rs.getInt("day");
                String date = String.format("%04d-%02d-%02d", year, month, day);
                String category = rs.getString("category");

                if(!isIncome)total += amount;
            }
        }
        catch (SQLException e) {
            throw new RuntimeException("DBの追加に失敗しました。", e);
        }

        return total;
    }

    public void init()
    {
        String sql = """
                CREATE TABLE IF NOT EXISTS transactions(
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    isIncome INTEGER,
                    amount INTEGER,
                    memo TEXT,
                    year INTEGER,
                    month INTEGER,
                    day INTEGER,
                    category TEXT
                )""";

        try(Connection conn = DriverManager.getConnection(
                "jdbc:sqlite:transactions.db");
            Statement stmt = conn.createStatement())
        {
            stmt.execute(sql);
        }
        catch(SQLException e)
        {
            throw new RuntimeException("DBの準備に失敗しました。", e);
        }
    }

}
