package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionRepository {
    public void addTransaction(Transaction transaction)
    {
        String sql = "INSERT INTO transactions " +
                "(id, isIncome, amount, memo, year, month, day) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try(Connection conn = DriverManager.getConnection("jdbc:sqlite:transactions.db");
            PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1,transaction.getId());
            int isIncome = transaction.isIncome() ? 1 : 0;
            ps.setInt(2,isIncome);
            ps.setInt(3,transaction.getAmount());
            ps.setString(4,transaction.getMemo());
            ps.setInt(5,transaction.getYear());
            ps.setInt(6,transaction.getMonth());
            ps.setInt(7,transaction.getDay());
            ps.executeUpdate();
        }
        catch (SQLException e)
        {
            System.out.print("DBの追加に失敗しました。" + e.getMessage());
        }
    }

    public void addTransactionAll(List<Transaction> transactionList)
    {
        for(Transaction transaction : transactionList)
        {
            if(transaction == null)continue;

            addTransaction(transaction);
        }
    }

    public void updateTransaction(int id,Transaction updateTransaction)
    {
        String sql = "UPDATE transactions SET isIncome = ?, amount = ?, " +
                "memo = ?, year = ?, month = ?, day = ? WHERE id = ?";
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
            ps.setInt(7, id);
            ps.executeUpdate();
        }
        catch (SQLException e)
        {
            System.out.println("更新に失敗しました。" + e.getMessage());
        }
    }

    public void deleteTransaction(int id)
    {
        String sql = "DELETE FROM transactions WHERE id = ?";

        try(Connection conn = DriverManager.getConnection("jdbc:sqlite:transactions.db");
            PreparedStatement ps = conn.prepareStatement(sql))
        {
            ps.setInt(1,id);
            ps.executeUpdate();
        }
        catch (SQLException e)
        {
            System.out.println("削除に失敗しました。" + e.getMessage());
        }
    }

    public List<Transaction> getTransactionList()
    {
        ArrayList<Transaction> result = new ArrayList<>();
        String sql = "SELECT id,isIncome,amount,memo,year,month,day FROM transactions";

        try(Connection conn = DriverManager.getConnection("jdbc:sqlite:transactions.db");
            Statement stmt = conn.createStatement())
        {
            ResultSet rs =  stmt.executeQuery(sql);
            while(rs.next())
            {
                int id = rs.getInt("id");
                Boolean isIncome = rs.getInt("isIncome") == 1;
                int amount = rs.getInt("amount");
                String memo = rs.getString("memo");
                int year = rs.getInt("year");
                int month = rs.getInt("month");
                int day = rs.getInt("day");

                result.add(new Transaction(id,isIncome,amount,memo,year + "-" + month + "-" + day));
            }
        }
        catch (SQLException e)
        {
            System.out.print("DBの取得に失敗しました。" + e.getMessage());
        }

        return result;
    }

    public List<Transaction> getTransactionsByMonth(int searchYear,int searchMonth)
    {
        ArrayList<Transaction> result = new ArrayList<>();

        String sql = "SELECT id,isIncome,amount,memo,year,month,day FROM transactions " +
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
                Boolean isIncome = rs.getInt("isIncome") == 1;
                int amount = rs.getInt("amount");
                String memo = rs.getString("memo");
                int year = rs.getInt("year");
                int month = rs.getInt("month");
                int day = rs.getInt("day");

                result.add(new Transaction(id,isIncome,amount,memo,year + "-" + month + "-" + day));
            }
        }
        catch (SQLException e) {
            System.out.println("検索に失敗しました。" + e.getMessage());
        }

        return result;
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
                    day INTEGER
                )""";

        try(Connection conn = DriverManager.getConnection(
                "jdbc:sqlite:transactions.db");
            Statement stmt = conn.createStatement())
        {
            stmt.execute(sql);
        }
        catch(SQLException e)
        {
            System.out.println("DBの準備に失敗しました。" + e.getMessage());
        }
    }

}
