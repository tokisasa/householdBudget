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
    private final ListView<Transaction> listView = new ListView<>();

    private final MenuItem editItem = new MenuItem("編集");
    private final MenuItem deleteItem = new MenuItem("削除");

    private final Label income = new Label("0");
    private final Label expenditure = new Label("0");
    private final Label subtraction = new Label("0");

    private final LocalDate today = LocalDate.now();
    private int year = today.getYear();
    private int mouth = today.getMonthValue();
    private final Label nowDateTitle = new Label(year + "年" + mouth + "月");
    private final Button upButton = new Button("→");
    private final Button downButton = new Button("←");

    private final Label amountTitle = new Label("金額（円）");
    private final TextField amountField = new TextField();

    private final TextArea noteArea = new TextArea();

    private final Label dateTitle = new Label("日付");
    private final TextField dateField = new TextField(today.getYear() + "-" + today.getMonthValue() + "-" + today.getDayOfMonth());

    private final ComboBox<String> category = new ComboBox<>();

    private final RadioButton rb1 = new RadioButton("支出");
    private final RadioButton rb2 = new RadioButton("収入");

    private final Button addButton = new Button("保存");
    private final Button updateButton = new Button("更新");
    private final Button paypayButton = new Button("PayPayCSV読み込み");
    private final Button docomoBankButton = new Button("ドコモの銀行CSV読み込み");
    private final Button addReceiptButton = new Button("レシート読み込み");
    private VBox categoryBox;

    VBox root;
    MainView()
    {
        listView.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        ContextMenu menu = new ContextMenu(editItem, deleteItem);
        listView.setContextMenu(menu);


        Label title = new Label("家計簿");
        title.setFont(Font.font(20));

        //カテゴリー系
        Label categoryTitle = new Label("カテゴリー別支出");
        categoryTitle.setFont(Font.font(15));
        categoryBox = new VBox();
        nowDateTitle.setFont(Font.font(15));

        Region dateSpacer1 = new Region();
        HBox.setHgrow(dateSpacer1, Priority.ALWAYS);
        Region dateSpacer2 = new Region();
        HBox.setHgrow(dateSpacer2, Priority.ALWAYS);
        HBox dateButtonBox = new HBox(downButton, dateSpacer1,nowDateTitle, dateSpacer2,upButton);

        Label expenditureTitle = new Label("支出");
        expenditureTitle.setFont(Font.font(15));
        expenditure.setTextFill(Color.RED);
        expenditure.setFont(Font.font(15));

        Label incomeTitle = new Label("収入");
        incomeTitle.setFont(Font.font(15));
        income.setTextFill(Color.GREEN);
        income.setFont(Font.font(15));

        Label subtractionTitle = new Label("差し引き");
        subtractionTitle.setFont(Font.font(15));
        subtraction.setFont(Font.font(15));

        VBox expenditureBox = new VBox(expenditureTitle, expenditure);
        VBox incomeBox = new VBox(incomeTitle, income);
        VBox subtractionBox = new VBox(subtractionTitle,subtraction);


        category.getItems().addAll(
                "食費",
                "交通費",
                "娯楽費",
                "日用品",
                "その他"
        );
        category.setPromptText("カテゴリーを選択");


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

        Region spacer1 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);
        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);
        HBox textBox = new HBox(expenditureBox, spacer1,incomeBox, spacer2,subtractionBox);
        textBox.setPadding(new Insets(10));

        noteArea.setPromptText("メモ");

        dateField.setPromptText("日付");


        ToggleGroup group = new ToggleGroup();
        rb1.setToggleGroup(group);
        rb1.setSelected(true);
        rb2.setToggleGroup(group);
        HBox hbox = new HBox(10, rb1, rb2);


        Label noteTitle = new Label("メモ");
        VBox fieldBox = new VBox(
                listView,
                hbox,
                category,
                amountTitle,amountField,
                noteTitle,noteArea,
                dateTitle,dateField

        );

        HBox buttonBox = new HBox(20,addButton,updateButton,paypayButton,docomoBankButton,addReceiptButton);

        root = new VBox(title,dateButtonBox,textBox, categoryTitle,categoryBox,fieldBox,buttonBox);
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

    public void addCategoryExpenditure(String name, int amount, double ratio) {
        Label categoryTitle = new Label("          ・ " + name + " : " + amount + "円");
        categoryTitle.setFont(Font.font(15));

        ProgressBar categoryTitleBar = new ProgressBar(ratio);
        categoryTitleBar.setMinHeight(16);
        categoryTitleBar.setPrefHeight(16);
        categoryTitleBar.setMaxHeight(16);
        categoryTitleBar.setMinWidth(300);
        categoryTitleBar.setPrefWidth(300);
        categoryTitleBar.setMaxWidth(300);
        Label space = new Label("                              ");
        HBox Box = new HBox(space,categoryTitleBar);
        categoryBox.getChildren().addAll(categoryTitle,Box);
    }

    public void clearCategoryBox()
    {
        categoryBox.getChildren().clear();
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

    public ComboBox<String> getCategory() {return category;}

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
