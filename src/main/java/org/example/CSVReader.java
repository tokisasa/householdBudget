package org.example;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public class CSVReader {
    public List<Transaction> readDocomoBankCSV(File file) throws IOException {
        List<Transaction> transactionList = new ArrayList<>();

        String data = Files.readString(
                file.toPath(), Charset.forName("Windows-31J")
        );

        if(data.startsWith("\uFEFF"))
        {
            data = data.substring(1);
        }

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .get();

        try(CSVParser parser = CSVParser.parse(data, format))
        {
            for(CSVRecord record : parser)
            {
                String date = record.get("日付");
                date = date.split(" ")[0];
                date = date.replace("/", "-");

                String name = record.get("内容");
                if(name.contains("PayPay")) continue;

                String expenditure = record.get("出金金額(円)");
                String income = record.get("入金金額(円)");
                String category = "その他";

                Transaction newTransaction;
                if(!expenditure.isEmpty())
                {
                    newTransaction = new Transaction(-1,false, Integer.parseInt(expenditure.replace(",", "")), name, date,category);

                }
                else {
                    newTransaction = new Transaction(-1,true, Integer.parseInt(income.replace(",", "")), name, date,category);
                }
                transactionList.add(newTransaction);
            }
        }

        return transactionList;
    }

    public List<Transaction> readPayPayCSV(File file) throws IOException {
        List<Transaction> transactionList = new ArrayList<>();

        String data = Files.readString(
                file.toPath(), StandardCharsets.UTF_8
        );

        if(data.startsWith("\uFEFF"))
        {
            data = data.substring(1);
        }

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()
                .setSkipHeaderRecord(true)
                .get();

        try(CSVParser parser = CSVParser.parse(data, format))
        {
            int i = 0;
            for(CSVRecord record : parser)
            {
                String date = record.get("取引日");
                date = date.split(" ")[0];
                date = date.replace("/", "-");

                String name = record.get("取引先");
                String type = record.get("取引内容");

                String expenditure = record.get("出金金額（円）");
                String income = record.get("入金金額（円）");

                String category = "その他";
                Transaction newTransaction = null;
                switch (type) {
                    case "チャージ","ポイント獲得","銀行口座への出金","チャージ取り消し" -> {
                        continue;
                    }
                    case "支払い","送金（譲渡）","寄付","請求書払い"->
                            newTransaction = new Transaction(-1, false, Integer.parseInt(expenditure.replace(",", "")), name, date,category);

                    case "受け取り","返金","給与" ->
                            newTransaction = new Transaction(-1, true, Integer.parseInt(income.replace(",", "")), name, date,category);
                    default -> System.out.println("未対応の取引：" + type + " / " + name + " / 出金 " + expenditure + " / 入金 " + income);
                }
                transactionList.add(newTransaction);
                i++;
            }
        }
        return transactionList;
    }
}
