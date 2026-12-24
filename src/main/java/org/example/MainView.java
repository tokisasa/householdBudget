package org.example;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.time.LocalDate;

public class MainView {
    private ListView<Transaction> listView = new ListView();

    private MenuItem editItem = new MenuItem("編集");
    private MenuItem deleteItem = new MenuItem("削除");
    private ContextMenu menu = new ContextMenu(editItem,deleteItem);

    private Label income = new Label("0");
    private Label expenditure = new Label("0");
    private Label subtraction = new Label("0");
    private Label title = new Label("家計簿");

    private LocalDate today = LocalDate.now();
    private int year = today.getYear();
    private int mouth = today.getMonthValue();
    private Label nowDateTitle = new Label(year + "年" + mouth + "月");
    private Button upButton = new Button("→");
    private Button downButton = new Button("←");

    private Region dateSpacer1 = new Region();
    private Region dateSpacer2 = new Region();

    private Label expenditureTitle = new Label("支出");
    private Label incomeTitle = new Label("収入");
    private Label subtractionTitle = new Label("差し引き");

    private Label amountTitle = new Label("金額（円）");
    private TextField amountField = new TextField();
    private Region spacer1 = new Region();
    private Region spacer2 = new Region();

    private Label noteTitle = new Label("メモ");
    private TextArea noteArea = new TextArea();

    private Label dateTitle = new Label("日付");
    private TextField dateField = new TextField(today.getYear() + "-" + today.getMonthValue() + "-" + today.getDayOfMonth());

    private ToggleGroup group = new ToggleGroup();
    private RadioButton rb1 = new RadioButton("支出");
    private RadioButton rb2 = new RadioButton("収入");

    private Button addButton = new Button("保存");
    private Button updateButton = new Button("更新");
    private Button paypayButton = new Button("PayPayCSV読み込み");
    private Button docomoBankButton = new Button("ドコモの銀行CSV読み込み");
    private Button addReceiptButton = new Button("レシート読み込み");

    VBox root = new VBox(10);
    MainView()
    {
        listView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        listView.setContextMenu(menu);

        title.setFont(Font.font(20));
        nowDateTitle.setFont(Font.font(15));

        HBox.setHgrow(dateSpacer1, Priority.ALWAYS);
        HBox.setHgrow(dateSpacer2, Priority.ALWAYS);
        HBox dateButtonBox = new HBox(downButton,dateSpacer1,nowDateTitle,dateSpacer2,upButton);

        expenditureTitle.setFont(Font.font(15));
        expenditure.setTextFill(Color.RED);
        expenditure.setFont(Font.font(15));

        incomeTitle.setFont(Font.font(15));
        income.setTextFill(Color.GREEN);
        income.setFont(Font.font(15));

        subtractionTitle.setFont(Font.font(15));
        subtraction.setFont(Font.font(15));

        VBox expenditureBox = new VBox(expenditureTitle, expenditure);
        VBox incomeBox = new VBox(incomeTitle, income);
        VBox subtractionBox = new VBox(subtractionTitle,subtraction);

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

        HBox.setHgrow(spacer1, Priority.ALWAYS);
        HBox.setHgrow(spacer2, Priority.ALWAYS);
        HBox textBox = new HBox(expenditureBox,spacer1,incomeBox,spacer2,subtractionBox);
        textBox.setPadding(new Insets(10));

        noteArea.setPromptText("メモ");

        dateField.setPromptText("日付");


        rb1.setToggleGroup(group);
        rb1.setSelected(true);
        rb2.setToggleGroup(group);
        HBox hbox = new HBox(10, rb1, rb2);


        VBox fieldBox = new VBox(
                listView,
                hbox,
                amountTitle,amountField,
                noteTitle,noteArea,
                dateTitle,dateField

        );

        HBox buttonBox = new HBox(20,addButton,updateButton,paypayButton,docomoBankButton,addReceiptButton);

        root = new VBox(title,dateButtonBox,textBox,fieldBox,buttonBox);
    }

    public void incrementMouth()
    {
        mouth++;
        if(mouth > 12)
        {
            year++;
            mouth = 1;
        }
    }

    public void decrementMouth()
    {
        mouth--;
        if(mouth < 1)
        {
            year--;
            mouth = 12;
        }
    }

    public ListView<Transaction> getListView() {return listView;}

    public Label getIncome() {return income;}
    public Label getExpenditure() {return expenditure;}
    public Label getSubtraction() {return subtraction;}

    public VBox getRoot()
    {
        return root;
    }

    public int getYear()
    {
        return year;
    }
    public int getMouth()
    {
        return mouth;
    }

    public Button getUpButton()
    {
        return upButton;
    }
    public Button getDownButton() {return downButton;}

    public Label getNowDateTitle() {return nowDateTitle;}

    public Label getDateTitle() {return dateTitle;}
    public TextField getDateField()
    {
        return dateField;
    }

    public Button getAddButton(){return addButton;}
    public RadioButton getRb1(){return rb1;}
    public RadioButton getRb2(){return rb2;}
    public TextField getAmountField(){return amountField;}
    public TextArea getNoteArea() {return noteArea;}

    public Button getPaypayButton() {return paypayButton;}
    public Button getDocomoBankButton() {return docomoBankButton;}

    public MenuItem getEditItem() {return editItem;}
    public MenuItem getDeleteItem() {return deleteItem;}

    public Button getUpdateButton() {return updateButton;}

    public Button getAddReceiptButton() {return addReceiptButton;}
}
