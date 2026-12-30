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

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;

public class App extends Application {
    static TransactionRepository transactionRepository = new TransactionRepository();
    static ReceiptOcr receiptOcr = new ReceiptOcr();
    static CSVReader csvReader = new CSVReader();
    static MainView mainView = new MainView();
    static int updateId = -1;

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
        stage.setTitle("家計簿");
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

            try {
                amountField.setStyle("");
                Integer.parseInt(amountField.getText());
            } catch (NumberFormatException var2) {
                showError("保存できませんでした","金額・メモ・日付を確認してください。\n日付は 20YY-MM-DD の形です。");
                return;
            }
            String memo = noteArea.getText();
            if (memo == null || memo.isBlank() || !changeStringDay(dateField.getText())) {
                showError("保存できませんでした", "メモと日付を確認してください。\n日付は 20YY-MM-DD の形です。");
                return;
            }

            if (changeStringDay(dateField.getText()) &&
                    !amountField.getText().isEmpty() && !noteArea.getText().isEmpty() && !dateField.getText().isEmpty()) {

                Transaction newTransaction = new Transaction(-1,rb2.isSelected(),Integer.parseInt(amountField.getText()),noteArea.getText(),dateField.getText(),category);
                try {
                    transactionRepository.addTransaction(newTransaction);
                } catch (RuntimeException e) {
                    e.printStackTrace();
                    showError("保存できませんでした", e.getMessage());
                    return;
                }

                amountField.clear();
                noteArea.clear();
                mainView.getCategory().setValue("その他");
                updateId = -1;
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
        try {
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
        } catch (RuntimeException e) {
            e.printStackTrace();
            showError("画面の更新ができませんでした", e.getMessage());
            return;
        }


        income.setText("¥" + totalIncome);
        expenditure.setText("¥" + totalExpenditure);
        subtraction.setText("¥" + (totalIncome - totalExpenditure));


        String[] categorys = {"食費", "交通費", "娯楽費", "日用品", "その他"};

        record CategoryTotal(String category, int amount) {}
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
                int addNum = transactionRepository.addTransactionAll(transactionList);
                refreshList();
                new Alert(Alert.AlertType.INFORMATION,addNum+"件を追加しました。").showAndWait();

            } catch (IOException | IllegalArgumentException e) {
                showError("CSVを読み込めませんでした","選んだファイルがただしいか確認してください。");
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
            } catch (IOException | IllegalArgumentException e) {
                showError("CSVを読み込めませんでした","選んだファイルがただしいか確認してください。");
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
                List<Transaction> selectedList = listView.getSelectionModel().getSelectedItems();
                if(selectedList.isEmpty())
                {
                    return;
                }

                Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "この取引を削除しますか？");
                if (alert.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;


                try {
                    transactionRepository.deleteTransaction(selectedList);
                } catch (RuntimeException e) {
                    e.printStackTrace();
                    showError("削除できませんでした", e.getMessage());
                    return;
                }
                updateId = -1;
                refreshList();
        });

        editItem.setOnAction((event) -> {
            Transaction selected = listView.getSelectionModel().getSelectedItem();

            if(selected == null)
            {
                System.out.println("取引が選択されていない");
                return;
            }


            if(selected.isIncome())rb2.setSelected(true);
            else rb1.setSelected(true);
            category.setValue(selected.getCategory());
            amountField.setText(String.valueOf(selected.getAmount()));
            noteArea.setText(selected.getMemo());
            dateField.setText(String.format("%04d-%02d-%02d",selected.getYear(), selected.getMonth(), selected.getDay()));

            updateId = selected.getId();
        });
    }

    public static void updateButton() {
        Button updateButton = mainView.getUpdateButton();
        RadioButton rb2 = mainView.getRb2();
        TextField amountField = mainView.getAmountField();
        TextArea noteArea = mainView.getNoteArea();
        TextField dateField = mainView.getDateField();

        updateButton.setOnAction((event) -> {
            String category = mainView.getCategory().getValue();

            if(updateId == -1)return;

            try {
                amountField.setStyle("");
                Integer.parseInt(amountField.getText());
            } catch (NumberFormatException var2) {
                showError("ほぞんできませんでした","金額・メモ・日付を確認してください。\n日付は 20YY-MM-DD の形です。");
                return;
            }
            String memo = noteArea.getText();
            if (memo == null || memo.isBlank() || !changeStringDay(dateField.getText())) {
                showError("保存できませんでした", "メモと日付を確認してください。\n日付は 20YY-MM-DD の形です。");
                return;
            }
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "この取引を更新しますか？");
            if (alert.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;

            if (changeStringDay(dateField.getText()) &&
                    !amountField.getText().isEmpty() && !noteArea.getText().isEmpty() && !dateField.getText().isEmpty()) {

                Transaction updateTransaction = new Transaction(transactionRepository.getTransactionList().size() + 1,rb2.isSelected(),Integer.parseInt(amountField.getText()),noteArea.getText(),dateField.getText(),category);
                try {
                    transactionRepository.updateTransaction(updateId,updateTransaction);
                } catch (RuntimeException e) {
                    e.printStackTrace();
                    showError("更新できませんでした", e.getMessage());
                    return;
                }

                updateId = -1;
                amountField.clear();
                noteArea.clear();
                mainView.getCategory().setValue("その他");
                refreshList();

            }
        });
    }

    public static void addReceiptButton(Stage stage) {
        Button addReceiptButton = mainView.getAddReceiptButton();

        Button updateButton = mainView.getUpdateButton();
        RadioButton rb1 = mainView.getRb1();
        RadioButton rb2 = mainView.getRb2();
        TextField amountField = mainView.getAmountField();
        TextArea noteArea = mainView.getNoteArea();
        TextField dateField = mainView.getDateField();
        addReceiptButton.setOnAction((event) -> {
            ComboBox<String> category = mainView.getCategory();

            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("レシートの写真を選択");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("画像ファイル", "*.jpg", "*.jpeg", "*.png"));
            File file = fileChooser.showOpenDialog(stage);


            if(file == null)
            {
                return;
            }
            Task<Transaction> task = new Task<>() {
                @Override protected Transaction call() throws Exception {
                    return receiptOcr.extractReceipt(file.toPath());
                }
            };
            Stage loading = createLoading(stage, "レシートを読み取っています…");
            loading.setOnCloseRequest(e -> task.cancel());

            task.setOnSucceeded(e -> {

                loading.close();
                updateId = -1;
                if(task.getValue().isIncome())rb2.setSelected(true);
                else rb1.setSelected(true);
                category.setValue(task.getValue().getCategory());
                amountField.setText(String.valueOf(task.getValue().getAmount()));
                noteArea.setText(task.getValue().getMemo());
                dateField.setText(String.format("%04d-%02d-%02d",task.getValue().getYear(), task.getValue().getMonth(), task.getValue().getDay()));
            });

            task.setOnFailed(e -> {
                loading.close();
                task.getException().printStackTrace();
                showError("レシートを読み込めませんでした", "Ollamaが起動しているか、写真が正しいか確認してください。");
            });

            loading.show();
            Thread thread = new Thread(task);
            thread.setDaemon(true);
            thread.start();
        });
    }

    public static void showError(String hearder,String message)
    {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("エラー");
        alert.setHeaderText(hearder);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static Stage createLoading(Stage stage,String message)
    {
        VBox box = new VBox(16, new ProgressIndicator(),new Label(message));
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(24));

        Stage loading = new Stage();
        loading.initOwner(stage);
        loading.initModality(Modality.WINDOW_MODAL);
        loading.setResizable(false);
        loading.setTitle("読み込み中");
        loading.setScene(new Scene(box, 260, 160));
        return loading;
    }


}