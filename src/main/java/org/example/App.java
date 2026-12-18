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

        refreshList(listView,expenditure,income);

        Label subtractionTitle = new Label("差し引き");
        subtractionTitle.setFont(Font.font(15));
        Label subtraction = new Label("0");
        subtraction.setFont(Font.font(15));
        VBox textBox = new VBox(new Node[]{expenditureTitle, expenditure, incomeTitle, income,subtractionTitle,subtraction});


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
        addButton(listView,addButton,expenditure,income,
                rb1,amountField,noteArea,dateField);

        VBox root = new VBox(title,textBox,fieldBox,addButton);
        Scene scene = new Scene(root,(double)400.0F, (double)600.0F);
        stage.setScene(scene);
        stage.show();
    }

    public static void addButton(ListView<Transaction> listView,Button addButton,Label expenditure,Label income,RadioButton rb1,TextField amountField,TextArea noteArea,TextField dateField) {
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
                Transaction newTransaction = new Transaction(rb1.isSelected(),Integer.parseInt(amountField.getText()),noteArea.getText(),dateField.getText());
                transactionRepository.addTransaction(newTransaction);

                amountField.clear();
                noteArea.clear();
                dateField.clear();
                refreshList(listView,expenditure,income);
            }
        });
    }


    public static void refreshList(ListView<Transaction> listView,Label expenditure,Label income) {
        listView.getItems().clear();

        for(Transaction transaction : transactionRepository.getTransactionList())
        {
            if(transaction.isIncome())
            {
                expenditure.setText(String.valueOf(Integer.parseInt(expenditure.getText()) + transaction.getAmount()));
            }
            listView.getItems().add(transaction);
        }

    }
}