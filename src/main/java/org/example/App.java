package org.example;
import java.util.ArrayList;
import java.util.List;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javafx.scene.control.MenuItem;


public class App extends Application {
    static TransactionRepository transactionRepository = new TransactionRepository();
    static ReceiptOcr receiptOcr = new ReceiptOcr();
    static CSVReader csvReader = new CSVReader();
    static MainView mainView = new MainView();


    public void start(Stage stage){
        transactionRepository.init();
        refreshList();




        setupDateValidation();
        chengeViewMouth();


        addButton();

        updateButton();

        paypayCSV(stage);


        docomoBankCSV(stage);

        setupTransactionContextMenu();


        addReceiptButton(stage);



        Scene scene = new Scene(mainView.getRoot(),600.0F,800.0F);
        stage.setScene(scene);
        stage.show();
    }

    public static void chengeViewMouth()
    {
        Button upButton = mainView.getUpButton();
        Button downButton = mainView.getDownButton();
        Label nowDateTitle = mainView.getNowDateTitle();

        upButton.setOnAction((event) -> {
            mainView.incrementMouth();
            nowDateTitle.setText(mainView.getYear() + "年" + mainView.getMouth() + "月");
            refreshList();
        });
        downButton.setOnAction((event) -> {
            mainView.decrementMouth();
            nowDateTitle.setText(mainView.getYear() + "年" + mainView.getMouth() + "月");
            refreshList();
        });

    }
    public static void setupDateValidation()
    {
        TextField dateField = mainView.getDateField();
        Label dateTitle = mainView.getDateTitle();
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
    }
    public static void addButton() {
        Button addButton = mainView.getAddButton();
        RadioButton rb2 = mainView.getRb2();
        TextField amountField =mainView.getAmountField();
        TextArea noteArea = mainView.getNoteArea();
        TextField dateField = mainView.getDateField();
        addButton.setOnAction((event) -> {
            String category = mainView.getCategory().getValue();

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

                Transaction newTransaction = new Transaction(-1,rb2.isSelected(),Integer.parseInt(amountField.getText()),noteArea.getText(),dateField.getText(),category);
                transactionRepository.addTransaction(newTransaction);

                amountField.clear();
                noteArea.clear();
                refreshList();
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

    public static void refreshList() {
        ListView<Transaction> listView = mainView.getListView();
        int mouth = mainView.getMouth();
        int year = mainView.getYear();
        Label income = mainView.getIncome();
        Label expenditure = mainView.getExpenditure();
        Label subtraction = mainView.getSubtraction();

        listView.getItems().clear();
        int totalIncome = 0;
        int totalExpenditure = 0;
        for(Transaction transaction : transactionRepository.getTransactionsByMonth(year,mouth))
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


        String[] categorys = {"食費", "交通費", "娯楽費", "日用品", "その他"};

        record CategoryTotal(String category, int amount) {};
        List<CategoryTotal> categoryTotals = new ArrayList<>();
        mainView.clearCategoryBox();
        int total = 0;
        for(String category : categorys)
        {
            int amount = transactionRepository.getTransactionsByCategoryAndMouth(year,mouth,category);

            if(amount == 0)continue;
            categoryTotals.add(new CategoryTotal(category,amount));
            total += amount;
        }
        for(CategoryTotal categoryTotal : categoryTotals)
        {
            String category = categoryTotal.category();
            int amount = categoryTotal.amount();
            double ratio = (total == 0) ? 0.0 : (double) amount / total;
            mainView.addCategoryExpenditure(category,amount,ratio);
        }
    }

    //CSV
    public static void paypayCSV(Stage stage) {
        Button paypayButton = mainView.getPaypayButton();

        paypayButton.setOnAction((event) -> {

            File file = selectCSVFile(stage,"PayPayの取引履歴を選択");
            if(file == null)return;

            try {
                List<Transaction> transactionList = csvReader.readPayPayCSV(file);
                transactionRepository.addTransactionAll(transactionList);
                refreshList();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public static void docomoBankCSV(Stage stage) {
        Button docomoButton = mainView.getDocomoBankButton();

        docomoButton.setOnAction((event) -> {
            File file = selectCSVFile(stage,"ドコモ銀行の取引履歴を選択");
            if(file == null)
            {
                return;
            }

            try {
                List<Transaction> transactionList = csvReader.readDocomoBankCSV(file);
                transactionRepository.addTransactionAll(transactionList);
                refreshList();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }

        });
    }

    public static File selectCSVFile(Stage stage,String title)
    {
        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle(title);
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSVファイル","*.csv"));
        return fileChooser.showOpenDialog(stage);
    }
    public static void setupTransactionContextMenu()
    {
        MenuItem editItem = mainView.getEditItem();
        MenuItem deleteItem = mainView.getDeleteItem();
        TextField amountField = mainView.getAmountField();
        TextArea noteArea = mainView.getNoteArea();
        TextField dateField = mainView.getDateField();
        RadioButton rb1 = mainView.getRb1();
        RadioButton rb2 = mainView.getRb2();
        ComboBox<String> category = mainView.getCategory();

        ListView<Transaction> listView = mainView.getListView();
        deleteItem.setOnAction((event) -> {
                Transaction selected = listView.getSelectionModel().getSelectedItem();
                if(selected == null)
                {
                    return;
                }
                transactionRepository.deleteTransaction(selected.getId());
                refreshList();
        });

        editItem.setOnAction((event) -> {
            System.out.println("編集ボタンが押された");
            Transaction selected = listView.getSelectionModel().getSelectedItem();

            if(selected == null)
            {
                System.out.println("取引が選択されていない");
                return;
            }


            System.out.println("カテゴリー：" + selected.getCategory());
            if(selected.isIncome())rb2.setSelected(true);
            else rb1.setSelected(true);
            System.out.println("取得したカテゴリー：" + selected.getCategory());

            category.setValue(selected.getCategory());

            System.out.println("設定後のカテゴリー：" + category.getValue());
            System.out.println("カテゴリー一覧：" + category.getItems());
            amountField.setText(String.valueOf(selected.getAmount()));
            noteArea.setText(selected.getMemo());
            dateField.setText(selected.getYear() + "-" + selected.getMonth() + "-"+ selected.getDay());
        });
    }

    public static void updateButton() {
        Button updateButton = mainView.getUpdateButton();
        RadioButton rb2 = mainView.getRb2();
        TextField amountField = mainView.getAmountField();
        TextArea noteArea = mainView.getNoteArea();
        TextField dateField = mainView.getDateField();
        ListView<Transaction> listView = mainView.getListView();

        updateButton.setOnAction((event) -> {
            String category = mainView.getCategory().getValue();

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

                Transaction updateTransaction = new Transaction(transactionRepository.getTransactionList().size() + 1,rb2.isSelected(),Integer.parseInt(amountField.getText()),noteArea.getText(),dateField.getText(),category);
                transactionRepository.updateTransaction(selected.getId(),updateTransaction);

                amountField.clear();
                noteArea.clear();
                refreshList();
            }
        });
    }

    public static void addReceiptButton(Stage stage) {
        Button addReceiptButton = mainView.getAddReceiptButton();
        addReceiptButton.setOnAction((event) -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("レシートとの写真を選択");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("jpg","*.JPG"));

            File file = fileChooser.showOpenDialog(stage);
            if(file == null)
            {
                return;
            }
            Transaction transaction;
            try {
                transaction = receiptOcr.extractReceipt(file.toPath());
                transactionRepository.addTransaction(transaction);
                refreshList();
            } catch (IOException | InterruptedException e) {
                throw new RuntimeException(e);
            }
        });
    }
}