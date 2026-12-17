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
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class App extends Application {
    static TransactionRepository transactionRepository = new TransactionRepository();

    public void start(Stage stage) {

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
        VBox textBox = new VBox(new Node[]{expenditureTitle, expenditure, incomeTitle, income,subtractionTitle,subtraction});


        TextField amountField = new TextField();
        amountField.setPromptText("金額");
        TextField noteField = new TextField();
        noteField.setPromptText("メモ");
        TextField dateField = new TextField();
        dateField.setPromptText("日付");

        ToggleGroup group = new ToggleGroup();
        RadioButton rb1 = new RadioButton("支出");
        rb1.setToggleGroup(group);
        rb1.setSelected(true);
        RadioButton rb2 = new RadioButton("収入");
        rb2.setToggleGroup(group);
        HBox hbox = new HBox(10, rb1, rb2);
        VBox fieldBox = new VBox(new Node[]{amountField, noteField, dateField, hbox});


        Button addButton = new Button("保存");
        addButton(addButton,rb1,amountField,noteField,dateField);

        VBox root = new VBox(title,textBox,fieldBox,addButton);
        Scene scene = new Scene(root,(double)400.0F, (double)600.0F);
        stage.setScene(scene);
        stage.show();
    }

    public static void addButton(Button addButton,RadioButton rb1,TextField amountField,TextField noteField,TextField dateField) {
        addButton.setOnAction((event) -> {

            boolean isNumeric = false;
            try {
                Integer.parseInt(amountField.getText());
                isNumeric = true;
            } catch (NumberFormatException var2) {
                isNumeric = false;
            }
            if (isNumeric && !amountField.getText().isEmpty() && !noteField.getText().isEmpty() && !dateField.getText().isEmpty()) {
                Transaction newTransaction = new Transaction(rb1.isSelected(),Integer.parseInt(amountField.getText()),noteField.getText(),dateField.getText());
                transactionRepository.addTransaction(newTransaction);

                amountField.clear();
                noteField.clear();
                dateField.clear();
            }
        });
    }
}