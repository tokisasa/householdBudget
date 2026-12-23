package org.example;
import java.nio.charset.Charset;
import java.util.StringJoiner;
import javafx.application.Application;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.stage.FileChooser;
import java.io.File;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.LocalDate;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;

import javax.swing.*;


public class App extends Application {
    static TransactionRepository transactionRepository = new TransactionRepository();
    static ReceiptOcr receiptOcr = new ReceiptOcr();
    static LocalDate today = LocalDate.now();
    static Integer year = today.getYear();
    static Integer mouth = today.getMonthValue();
    public void start(Stage stage) throws IOException, InterruptedException {
        ListView<Transaction> listView = new ListView();
        listView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        MenuItem editItem = new MenuItem("編集");
        MenuItem deleteItem = new MenuItem("削除");

        ContextMenu menu = new ContextMenu(editItem,deleteItem);
        listView.setContextMenu(menu);

        Label title = new Label("家計簿");
        title.setFont(Font.font(20));

        Label nowDateTitle = new Label(year + "年" + mouth + "月");
        nowDateTitle.setFont(Font.font(15));

        Button upButton = new Button("→");
        Button downButton = new Button("←");

        Region dateSpacer1 = new Region();
        Region dateSpacer2 = new Region();
        HBox.setHgrow(dateSpacer1, Priority.ALWAYS);
        HBox.setHgrow(dateSpacer2, Priority.ALWAYS);
        HBox dateButtonBox = new HBox(downButton,dateSpacer1,nowDateTitle,dateSpacer2,upButton);
        dateButtonBox.setPadding(new Insets(10));




        Label expenditureTitle = new Label("支出");
        expenditureTitle.setFont(Font.font(15));
        Label expenditure = new Label("0");
        expenditure.setTextFill(Color.RED);
        expenditure.setFont(Font.font(15));

        Label incomeTitle = new Label("収入");
        incomeTitle.setFont(Font.font(15));
        Label income = new Label("0");
        income.setTextFill(Color.GREEN);
        income.setFont(Font.font(15));


        Label subtractionTitle = new Label("差し引き");
        subtractionTitle.setFont(Font.font(15));
        Label subtraction = new Label("0");
        subtraction.setFont(Font.font(15));

        refreshList(listView,income,expenditure,subtraction);
        VBox expenditureBox = new VBox(expenditureTitle, expenditure);
        VBox incomeBox = new VBox(incomeTitle, income);
        VBox subtractionBox = new VBox(subtractionTitle,subtraction);

        Region spacer1 = new Region();
        Region spacer2 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);
        HBox.setHgrow(spacer2, Priority.ALWAYS);
        HBox textBox = new HBox(expenditureBox,spacer1,incomeBox,spacer2,subtractionBox);
        textBox.setPadding(new Insets(10));

        Label amountTitle = new Label("金額（円）");
        TextField amountField = new TextField();
        amountField.setPromptText("金額");
        amountField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.isBlank()) {
                try {
                    Integer.parseInt(amountField.getText());
                    amountField.setStyle("");
                    amountTitle.setTextFill(Color.BLACK);
                    amountTitle.setText("金額（円）");
                } catch (NumberFormatException var2) {
                    amountField.setStyle("-fx-text-box-border: red; -fx-focus-color: red;");
                    amountTitle.setTextFill(Color.RED);
                    amountTitle.setText("金額（円）　※数字を入力してください");
                }
            }
        });

        Label noteTitle = new Label("メモ");
        TextArea noteArea = new TextArea();
        noteArea.setPromptText("メモ");

        Label dateTitle = new Label("日付");
        TextField dateField = new TextField(today.getYear() + "-" + today.getMonthValue() + "-" + today.getDayOfMonth());
        dateField.setPromptText("日付");
        dateField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && !newVal.isBlank()) {
                if(changeStringDay(dateField.getText()))
                {
                    dateField.setStyle("");
                    dateTitle.setTextFill(Color.BLACK);
                    dateTitle.setText("日付 (20XX-00-00)");
                }
                else
                {
                    dateField.setStyle("-fx-text-box-border: red; -fx-focus-color: red;");
                    dateTitle.setTextFill(Color.RED);
                    dateTitle.setText("日付 (20XX-00-00) ");
                }
            }
        });

        ToggleGroup group = new ToggleGroup();
        RadioButton rb1 = new RadioButton("支出");
        rb1.setToggleGroup(group);
        rb1.setSelected(true);
        RadioButton rb2 = new RadioButton("収入");
        rb2.setToggleGroup(group);
        HBox hbox = new HBox(10, rb1, rb2);

        VBox fieldBox = new VBox(
                listView,
                hbox,
                amountTitle,amountField,
                noteTitle,noteArea,
                dateTitle,dateField

        );


        chengeViewMouth(upButton,downButton,nowDateTitle,listView,income,expenditure,subtraction);

        Button addButton = new Button("保存");
        addButton(listView,addButton,income,expenditure,subtraction,
                rb2,amountField,noteArea,dateField);

        Button updateButton = new Button("更新");
        updateButton(listView,updateButton,income,expenditure,subtraction,
                rb2,amountField,noteArea,dateField);

        Button paypayButton = new Button("PayPayCSV読み込み");
        paypayCSV(listView,paypayButton,stage,income,expenditure,subtraction);

        Button docomoBankButton = new Button("ドコモの銀行CSV読み込み");
        docomoBankCSV(listView,docomoBankButton,stage,income,expenditure,subtraction);

        setupTransactionContextMenu(listView,editItem,deleteItem,amountField,noteArea,dateField,rb1,rb2,income,expenditure,subtraction);

        Button addReceiptButton = new Button("レシート読み込み");
        addReceiptButton(stage,listView,addReceiptButton,income,expenditure,subtraction);

        HBox buttonBox = new HBox(20,addButton,updateButton,paypayButton,docomoBankButton,addReceiptButton);

        VBox root = new VBox(title,dateButtonBox,textBox,fieldBox,buttonBox);
        Scene scene = new Scene(root,(double)400.0F, (double)600.0F);
        stage.setScene(scene);
        stage.show();
    }

    public static void chengeViewMouth(Button upButton,Button downButton,Label nowDateTitle,
                                       ListView<Transaction> listView,Label income,Label expenditure,Label subtraction)
    {
        upButton.setOnAction((event) -> {
            mouth++;

            if(mouth > 12)
            {
                year++;
                mouth = 1;
            }
            nowDateTitle.setText(year + "年" + mouth + "月");
            refreshList(listView,income,expenditure,subtraction);
        });
        downButton.setOnAction((event) -> {
            mouth--;
            if(mouth < 1)
            {
                year--;
                mouth = 12;
            }
            nowDateTitle.setText(year + "年" + mouth + "月");
            refreshList(listView,income,expenditure,subtraction);
        });

    }

    public static void addButton(ListView<Transaction> listView,Button addButton,Label income,Label expenditure,Label subtraction,
                                 RadioButton rb2,TextField amountField,TextArea noteArea,TextField dateField) {
        addButton.setOnAction((event) -> {

            boolean isNumeric;
            try {
                amountField.setStyle("");
                Integer.parseInt(amountField.getText());
                isNumeric = true;
            } catch (NumberFormatException var2) {
                isNumeric = false;
            }


            if (isNumeric && changeStringDay(dateField.getText()) &&
                    !amountField.getText().isEmpty() && !noteArea.getText().isEmpty() && !dateField.getText().isEmpty()) {

                Transaction newTransaction = new Transaction(transactionRepository.getTransactionList().size() + 1,rb2.isSelected(),Integer.parseInt(amountField.getText()),noteArea.getText(),dateField.getText());
                transactionRepository.addTransaction(newTransaction);

                amountField.clear();
                noteArea.clear();
                refreshList(listView,income,expenditure,subtraction);
            }
        });
    }

    public static boolean changeStringDay(String date)
    {
        try
        {
            LocalDate.parse(date);
            return true;
        }
        catch(DateTimeParseException e)
        {
            return false;
        }
    }
    public static void refreshList(ListView<Transaction> listView,Label income ,Label expenditure,Label subtraction) {
        listView.getItems().clear();
        int totalIncome = 0;
        int totalExpenditure = 0;
        for(Transaction transaction : transactionRepository.getNowMouth(year,mouth))
        {
            if(transaction.isIncome())
            {
                totalIncome += transaction.getAmount();
            }
            else
            {
                totalExpenditure += transaction.getAmount();
            }
            listView.getItems().add(transaction);
        }

        income.setText("¥" + totalIncome);
        expenditure.setText("¥" + totalExpenditure);
        subtraction.setText("¥" + (totalIncome - totalExpenditure));
    }

    public static void paypayCSV(ListView<Transaction> listView,Button button,Stage stage,Label income ,Label expenditure,Label subtraction) {
        button.setOnAction((event) -> {
                FileChooser fileChooser = new FileChooser();

                fileChooser.setTitle("PayPayの取引履歴を選択");
                fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSVファイル","*.csv"));

                File file = fileChooser.showOpenDialog(stage);
                if(file == null)
                {
                    return;
                }

            try {
                readPayPayCSV(file);
                refreshList(listView,income,expenditure,subtraction);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public static void readPayPayCSV(File file) throws IOException {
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
            for(CSVRecord record : parser)
            {
                String date = record.get("取引日");
                date = date.split(" ")[0];
                date = date.replace("/", "-");

                String name = record.get("取引先");
                String type = record.get("取引内容");

                String expenditure = record.get("出金金額（円）");
                String income = record.get("入金金額（円）");


                Transaction newTransaction = null;
                if(type.equals("チャージ"))
                {
                    continue;
                }
                else if(type.equals("支払い"))
                {
                    newTransaction = new Transaction(transactionRepository.getTransactionList().size() + 1,false, Integer.parseInt(expenditure.replace(",", "")), name, date);
                }
                else if(type.equals("受け取り"))
                {
                    newTransaction = new Transaction(transactionRepository.getTransactionList().size() + 1,true, Integer.parseInt(expenditure.replace(",", "")), name, date);
                }
                transactionRepository.addTransaction(newTransaction);
            }
        }
    }

    public static void setupTransactionContextMenu(ListView<Transaction> listView,MenuItem editItem,MenuItem deleateItem,
                                                   TextField amountField,TextArea noteArea,TextField dateField,RadioButton rb1,RadioButton rb2,
                                                   Label incomeLa ,Label expenditureLa,Label subtractionLa)
    {
        deleateItem.setOnAction((event) -> {
                Transaction selected = listView.getSelectionModel().getSelectedItem();
                if(selected == null)
                {
                    return;
                }
                transactionRepository.deleateTransaction(selected.getId());
                refreshList(listView,incomeLa,expenditureLa,subtractionLa);
        });

        editItem.setOnAction((event) -> {
            Transaction selected = listView.getSelectionModel().getSelectedItem();
            if(selected == null)
            {
                return;
            }

            if(selected.isIncome())rb2.setSelected(true);
            else rb1.setSelected(true);
            amountField.setText(String.valueOf(selected.getAmount()));
            noteArea.setText(selected.getMemo());
            dateField.setText(selected.getYear() + "-" + selected.getMonth() + "-"+ selected.getDay());
        });
    }

    public static void updateButton(ListView<Transaction> listView,Button updateButton,Label income,Label expenditure,Label subtraction,
                                 RadioButton rb2,TextField amountField,TextArea noteArea,TextField dateField) {
        updateButton.setOnAction((event) -> {

            Transaction selected = listView.getSelectionModel().getSelectedItem();
            if(selected == null)return;

            boolean isNumeric;
            try {
                amountField.setStyle("");
                Integer.parseInt(amountField.getText());
                isNumeric = true;
            } catch (NumberFormatException var2) {
                isNumeric = false;
            }
            if (isNumeric && changeStringDay(dateField.getText()) &&
                    !amountField.getText().isEmpty() && !noteArea.getText().isEmpty() && !dateField.getText().isEmpty()) {

                Transaction updateTransaction = new Transaction(transactionRepository.getTransactionList().size() + 1,rb2.isSelected(),Integer.parseInt(amountField.getText()),noteArea.getText(),dateField.getText());
                transactionRepository.updateTransaction(selected.getId(),updateTransaction);

                amountField.clear();
                noteArea.clear();
                refreshList(listView,income,expenditure,subtraction);
            }
        });
    }

    public static void addReceiptButton(Stage stage,ListView<Transaction> listView,Button addButton,Label incomeLa,Label expenditureLa,Label subtractionLa) throws IOException, InterruptedException {

        addButton.setOnAction((event) -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("レシートとの写真を選択");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("jpg","*.JPG"));

            File file = fileChooser.showOpenDialog(stage);
            if(file == null)
            {
                return;
            }
            Transaction transaction = null;
            try {
                transaction = receiptOcr.extractReceipt(transactionRepository.transactionList.size() + 1,file.toPath());
                transactionRepository.addTransaction(transaction);
                refreshList(listView,incomeLa,expenditureLa,subtractionLa);
            } catch (IOException e) {
                throw new RuntimeException(e);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public static void docomoBankCSV(ListView<Transaction> listView,Button button,Stage stage,Label income ,Label expenditure,Label subtraction) {
        button.setOnAction((event) -> {
            FileChooser fileChooser = new FileChooser();

            fileChooser.setTitle("ドコモの銀行の取引履歴を選択");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSVファイル","*.csv"));

            File file = fileChooser.showOpenDialog(stage);
            if(file == null)
            {
                return;
            }

            try {
                readDocomoBankCSV(file);
                refreshList(listView,income,expenditure,subtraction);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public static void readDocomoBankCSV(File file) throws IOException {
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

                String expenditure = record.get("出金金額(円)");
                String income = record.get("入金金額(円)");


                Transaction newTransaction = null;
                if(!expenditure.isEmpty())
                {
                    newTransaction = new Transaction(transactionRepository.getTransactionList().size() + 1,false, Integer.parseInt(expenditure.replace(",", "")), name, date);

                }
                else if(expenditure.isEmpty())
                {
                    newTransaction = new Transaction(transactionRepository.getTransactionList().size() + 1,true, Integer.parseInt(income.replace(",", "")), name, date);
                }
                else
                {
                    continue;
                }
                transactionRepository.addTransaction(newTransaction);
            }
        }
    }
}