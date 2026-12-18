package org.example;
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

public class App extends Application {
    static TransactionRepository transactionRepository = new TransactionRepository();

    public void start(Stage stage) {
        ListView<Transaction> listView = new ListView();
        listView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);


        Label title = new Label("家計簿");
        title.setFont(Font.font(20));

        Label expenditureTitle = new Label("支出");
        expenditureTitle.setFont(Font.font(15));
        Label expenditure = new Label("0");
        expenditure.setFont(Font.font(15));

        Label incomeTitle = new Label("収入");
        incomeTitle.setFont(Font.font(15));
        Label income = new Label("0");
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
        TextField dateField = new TextField();
        dateField.setPromptText("日付");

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


        Button addButton = new Button("保存");
        addButton(listView,addButton,income,expenditure,subtraction,
                rb2,amountField,noteArea,dateField);

        VBox root = new VBox(title,textBox,fieldBox,addButton);
        Scene scene = new Scene(root,(double)400.0F, (double)600.0F);
        stage.setScene(scene);
        stage.show();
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

            if (isNumeric && !amountField.getText().isEmpty() && !noteArea.getText().isEmpty() && !dateField.getText().isEmpty()) {
                Transaction newTransaction = new Transaction(rb2.isSelected(),Integer.parseInt(amountField.getText()),noteArea.getText(),dateField.getText());
                transactionRepository.addTransaction(newTransaction);

                amountField.clear();
                noteArea.clear();
                dateField.clear();
                refreshList(listView,income,expenditure,subtraction);
            }
        });
    }


    public static void refreshList(ListView<Transaction> listView,Label income ,Label expenditure,Label subtraction) {
        listView.getItems().clear();
        int totalIncome = 0;
        int totalExpenditure = 0;
        for(Transaction transaction : transactionRepository.getTransactionList())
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
}