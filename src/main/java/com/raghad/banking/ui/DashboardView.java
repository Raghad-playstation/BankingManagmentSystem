package com.raghad.banking.ui;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import com.raghad.banking.dao.AccountDAO;
import com.raghad.banking.dao.TransactionDAO;
import com.raghad.banking.model.Account;
import com.raghad.banking.model.Transaction;
import com.raghad.banking.model.User;
import com.raghad.banking.service.DepositWithdrawService;
import com.raghad.banking.service.TransferService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class DashboardView {

    private final BorderPane root;

    private final User user;

    private final Runnable onLogout;

    private final AccountDAO accountDAO;

    private final TransactionDAO transactionDAO;

    private final TransferService transferService;

    private final DepositWithdrawService depositWithdrawService;

    private VBox accountsBox;

    private VBox transactionsBox;

    private ScrollPane transactionsScrollPane;

    private Account selectedAccount;

    private ComboBox<Account> accountSelector;

    public DashboardView(
            User user,
            Runnable onLogout) {

        this.user = user;
        this.onLogout = onLogout;

        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
        this.transferService = new TransferService();
        this.depositWithdrawService = new DepositWithdrawService();

        root = new BorderPane();

        // =====================================================
        // TOP BAR
        // =====================================================

        HBox topBar = new HBox();

        topBar.setAlignment(Pos.CENTER_LEFT);

        topBar.setPadding(
                new Insets(20, 30, 20, 30)
        );

        Label bankName =
                new Label("RAGHAD BANK");

        bankName.setStyle(
                "-fx-font-size: 22px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        Button logoutButton =
                new Button("LOGOUT");

        logoutButton.setStyle(
                "-fx-background-color: white;" +
                "-fx-text-fill: #1769AA;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 6;" +
                "-fx-cursor: hand;"
        );

        logoutButton.setOnAction(event -> {

            if (onLogout != null) {
                onLogout.run();
            }
        });

        HBox.setHgrow(
                bankName,
                javafx.scene.layout.Priority.ALWAYS
        );

        topBar.getChildren().addAll(
                bankName,
                logoutButton
        );

        topBar.setStyle(
                "-fx-background-color: #1769AA;"
        );

        root.setTop(topBar);

        // =====================================================
        // MAIN CONTENT
        // =====================================================

        VBox content = new VBox(25);

        content.setPadding(
                new Insets(40)
        );

        content.setAlignment(
                Pos.TOP_LEFT
        );

        // =====================================================
        // WELCOME
        // =====================================================

        Label welcomeLabel =
                new Label(
                        "Welcome, "
                                + user.getFullName()
                                + "!"
                );

        welcomeLabel.setStyle(
                "-fx-font-size: 28px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label description =
                new Label(
                        "Manage your accounts and transactions."
                );

        description.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #6B778C;"
        );

        // =====================================================
        // ACCOUNTS TITLE
        // =====================================================

        Label accountsTitle =
                new Label("Your Accounts");

        accountsTitle.setStyle(
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        // =====================================================
        // ACCOUNTS BOX
        // =====================================================

        accountsBox =
                new VBox(15);

        // =====================================================
        // ACCOUNT SELECTOR
        // =====================================================

        Label selectorLabel =
                new Label("Selected Account:");

        selectorLabel.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #344563;"
        );

        accountSelector =
                new ComboBox<>();

        accountSelector.setPrefWidth(320);

        accountSelector.setPromptText(
                "Select an account"
        );

        accountSelector.setCellFactory(
                listView ->
                        new javafx.scene.control.ListCell<Account>() {

                            @Override
                            protected void updateItem(
                                    Account account,
                                    boolean empty) {

                                super.updateItem(
                                        account,
                                        empty
                                );

                                if (empty || account == null) {

                                    setText(null);

                                } else {

                                    setText(
                                            account.getAccountNumber()
                                                    + " - $"
                                                    + account.getBalance()
                                    );
                                }
                            }
                        }
        );

        accountSelector.setButtonCell(
                new javafx.scene.control.ListCell<Account>() {

                    @Override
                    protected void updateItem(
                            Account account,
                            boolean empty) {

                        super.updateItem(
                                account,
                                empty
                        );

                        if (empty || account == null) {

                            setText(null);

                        } else {

                            setText(
                                    account.getAccountNumber()
                                            + " - $"
                                            + account.getBalance()
                            );
                        }
                    }
                }
        );

        accountSelector.setOnAction(
                event -> {

                    selectedAccount =
                            accountSelector.getValue();

                    loadTransactions();
                }
        );

        HBox selectorBox =
                new HBox(10);

        selectorBox.setAlignment(
                Pos.CENTER_LEFT
        );

        selectorBox.getChildren().addAll(
                selectorLabel,
                accountSelector
        );

        // =====================================================
        // ACTION BUTTONS
        // =====================================================

        HBox actions =
                new HBox(15);

        Button depositButton =
                new Button("DEPOSIT");

        Button withdrawButton =
                new Button("WITHDRAW");

        Button transferButton =
                new Button("TRANSFER");

        Button refreshButton =
                new Button("REFRESH");

        for (Button button :
                new Button[]{
                        depositButton,
                        withdrawButton,
                        transferButton
                }) {

            button.setPrefSize(
                    140,
                    45
            );

            button.setStyle(
                    "-fx-background-color: #1769AA;" +
                    "-fx-text-fill: white;" +
                    "-fx-font-weight: bold;" +
                    "-fx-background-radius: 8;" +
                    "-fx-cursor: hand;"
            );
        }

        refreshButton.setPrefSize(
                110,
                45
        );

        refreshButton.setStyle(
                "-fx-background-color: white;" +
                "-fx-text-fill: #1769AA;" +
                "-fx-font-weight: bold;" +
                "-fx-border-color: #1769AA;" +
                "-fx-border-radius: 8;" +
                "-fx-background-radius: 8;" +
                "-fx-cursor: hand;"
        );

        actions.getChildren().addAll(
                depositButton,
                withdrawButton,
                transferButton,
                refreshButton
        );

        // =====================================================
        // DEPOSIT
        // =====================================================

        depositButton.setOnAction(event -> {

            if (!hasSelectedAccount()) {
                return;
            }

            showDepositDialog();
        });

        // =====================================================
        // WITHDRAW
        // =====================================================

        withdrawButton.setOnAction(event -> {

            if (!hasSelectedAccount()) {
                return;
            }

            showWithdrawDialog();
        });

        // =====================================================
        // TRANSFER
        // =====================================================

        transferButton.setOnAction(event -> {

            if (!hasSelectedAccount()) {
                return;
            }

            showTransferDialog();
        });

        // =====================================================
        // REFRESH
        // =====================================================

        refreshButton.setOnAction(event -> {

            loadAccounts();

            if (selectedAccount != null) {
                loadTransactions();
            }
        });

        // =====================================================
        // RECENT TRANSACTIONS
        // =====================================================

        Label transactionsTitle =
                new Label("Recent Transactions");

        transactionsTitle.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        transactionsBox =
                new VBox(8);

        transactionsBox.setPadding(
                new Insets(5)
        );

        transactionsBox.setFillWidth(true);

        // =====================================================
        // TRANSACTION SCROLL PANE
        // =====================================================

        transactionsScrollPane =
                new ScrollPane(
                        transactionsBox
                );

        transactionsScrollPane.setFitToWidth(true);

        transactionsScrollPane.setPrefHeight(260);

        transactionsScrollPane.setMinHeight(180);

        transactionsScrollPane.setMaxHeight(260);

        transactionsScrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );

        transactionsScrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );

        transactionsScrollPane.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-border-color: #E1E5EB;" +
                "-fx-border-radius: 8;" +
                "-fx-background-radius: 8;"
        );

        // =====================================================
        // LOAD ACCOUNTS
        // =====================================================

        loadAccounts();

        // =====================================================
        // ADD EVERYTHING
        // =====================================================

        content.getChildren().addAll(

                welcomeLabel,

                description,

                accountsTitle,

                accountsBox,

                selectorBox,

                actions,

                transactionsTitle,

                transactionsScrollPane
        );

        root.setCenter(content);

        root.setStyle(
                "-fx-background-color: #F5F7FA;"
        );
    }

    // =========================================================
    // LOAD ACCOUNTS
    // =========================================================

    private void loadAccounts() {

        accountsBox.getChildren().clear();

        accountSelector.getItems().clear();

        try {

            List<Account> accounts =
                    accountDAO.findByUserId(
                            user.getUserId()
                    );

            if (accounts.isEmpty()) {

                Label noAccount =
                        new Label(
                                "No accounts found."
                        );

                noAccount.setStyle(
                        "-fx-text-fill: #6B778C;"
                );

                accountsBox.getChildren().add(
                        noAccount
                );

                selectedAccount = null;

                transactionsBox.getChildren().clear();

                return;
            }

            for (Account account : accounts) {

                accountsBox.getChildren().add(
                        createAccountCard(account)
                );

                accountSelector.getItems().add(
                        account
                );
            }

            // Try to keep the previously selected account
            // after refreshing the dashboard.
            Account accountToSelect = null;

            if (selectedAccount != null) {

                for (Account account : accounts) {

                    if (account.getAccountId()
                            == selectedAccount.getAccountId()) {

                        accountToSelect = account;
                        break;
                    }
                }
            }

            if (accountToSelect == null) {

                accountToSelect =
                        accounts.get(0);
            }

            selectedAccount =
                    accountToSelect;

            accountSelector.setValue(
                    selectedAccount
            );

            loadTransactions();

        } catch (SQLException e) {

            Label error =
                    new Label(
                            "Unable to load accounts."
                    );

            error.setStyle(
                    "-fx-text-fill: #D32F2F;"
            );

            accountsBox.getChildren().add(
                    error
            );

            e.printStackTrace();
        }
    }

    // =========================================================
    // CREATE ACCOUNT CARD
    // =========================================================

    private VBox createAccountCard(
            Account account) {

        VBox card =
                new VBox(10);

        card.setPadding(
                new Insets(20)
        );

        card.setMaxWidth(
                Double.MAX_VALUE
        );

        Label accountTitle =
                new Label(
                        "Account "
                                + account.getAccountNumber()
                );

        accountTitle.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label balance =
                new Label(
                        "Balance: $"
                                + account.getBalance()
                );

        balance.setStyle(
                "-fx-font-size: 22px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #1769AA;"
        );

        Label status =
                new Label(
                        "Status: "
                                + account.getStatus()
                );

        status.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #344563;"
        );

        card.getChildren().addAll(
                accountTitle,
                balance,
                status
        );

        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #E1E5EB;" +
                "-fx-border-radius: 12;" +
                "-fx-border-width: 1;"
        );

        return card;
    }

    // =========================================================
    // LOAD TRANSACTIONS
    // =========================================================

    private void loadTransactions() {

        transactionsBox.getChildren().clear();

        if (selectedAccount == null) {

            Label message =
                    new Label(
                            "Select an account to view transactions."
                    );

            message.setStyle(
                    "-fx-text-fill: #6B778C;"
            );

            transactionsBox.getChildren().add(
                    message
            );

            return;
        }

        try {

            List<Transaction> transactions =
                    transactionDAO.findByAccountId(
                            selectedAccount.getAccountId()
                    );

            if (transactions.isEmpty()) {

                Label message =
                        new Label(
                                "No transactions yet."
                        );

                message.setStyle(
                        "-fx-text-fill: #6B778C;" +
                        "-fx-padding: 10;"
                );

                transactionsBox.getChildren().add(
                        message
                );

                return;
            }

            // Show ALL transactions.
            // The ScrollPane handles scrolling.
            for (Transaction transaction :
                    transactions) {

                transactionsBox.getChildren().add(
                        createTransactionRow(
                                transaction
                        )
                );
            }

        } catch (SQLException e) {

            Label error =
                    new Label(
                            "Unable to load transactions."
                    );

            error.setStyle(
                    "-fx-text-fill: #D32F2F;"
            );

            transactionsBox.getChildren().add(
                    error
            );

            e.printStackTrace();
        }
    }

    // =========================================================
    // CREATE TRANSACTION ROW
    // =========================================================

    private HBox createTransactionRow(
            Transaction transaction) {

        HBox row =
                new HBox(15);

        row.setAlignment(
                Pos.CENTER_LEFT
        );

        row.setPadding(
                new Insets(10, 12, 10, 12)
        );

        row.setMaxWidth(
                Double.MAX_VALUE
        );

        Label typeLabel =
                new Label(
                        transaction.getType()
                );

        typeLabel.setMinWidth(110);

        typeLabel.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #1769AA;"
        );

        Label amountLabel =
                new Label(
                        "$"
                                + transaction
                                .getAmount()
                );

        amountLabel.setMinWidth(90);

        amountLabel.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #172B4D;"
        );

        Label descriptionLabel =
                new Label(
                        transaction
                                .getDescription()
                );

        descriptionLabel.setWrapText(true);

        descriptionLabel.setMaxWidth(
                Double.MAX_VALUE
        );

        descriptionLabel.setStyle(
                "-fx-font-size: 13px;" +
                "-fx-text-fill: #6B778C;"
        );

        HBox.setHgrow(
                descriptionLabel,
                javafx.scene.layout.Priority.ALWAYS
        );

        row.getChildren().addAll(
                typeLabel,
                amountLabel,
                descriptionLabel
        );

        row.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 8;" +
                "-fx-border-color: #E1E5EB;" +
                "-fx-border-radius: 8;"
        );

        return row;
    }

    // =========================================================
    // FORMAT TRANSACTION
    // =========================================================

    private String formatTransaction(
            Transaction transaction) {

        String type =
                transaction.getType();

        String amount =
                transaction.getAmount()
                        .toString();

        String description =
                transaction.getDescription();

        return type
                + "   |   $"
                + amount
                + "   |   "
                + description;
    }

    // =========================================================
    // DEPOSIT DIALOG
    // =========================================================

    private void showDepositDialog() {

        if (selectedAccount == null) {

            showError(
                    "Please select an account first."
            );

            return;
        }

        Dialog<ButtonType> dialog =
                new Dialog<>();

        dialog.setTitle(
                "Deposit Money"
        );

        dialog.setHeaderText(
                "Deposit money into account "
                        + selectedAccount.getAccountNumber()
        );

        dialog.getDialogPane()
                .getButtonTypes()
                .addAll(
                        ButtonType.OK,
                        ButtonType.CANCEL
                );

        TextField amountField =
                new TextField();

        amountField.setPromptText(
                "Amount"
        );

        GridPane grid =
                new GridPane();

        grid.setHgap(10);

        grid.setVgap(15);

        grid.setPadding(
                new Insets(20)
        );

        grid.add(
                new Label("Account:"),
                0,
                0
        );

        grid.add(
                new Label(
                        selectedAccount.getAccountNumber()
                ),
                1,
                0
        );

        grid.add(
                new Label("Amount:"),
                0,
                1
        );

        grid.add(
                amountField,
                1,
                1
        );

        dialog.getDialogPane()
                .setContent(grid);

        dialog.showAndWait()
                .ifPresent(result -> {

                    if (result == ButtonType.OK) {

                        performDeposit(
                                amountField.getText()
                        );
                    }
                });
    }

    // =========================================================
    // PERFORM DEPOSIT
    // =========================================================

    private void performDeposit(
            String amountText) {

        if (selectedAccount == null) {

            showError(
                    "Please select an account first."
            );

            return;
        }

        if (amountText == null ||
                amountText.isBlank()) {

            showError(
                    "Please enter a deposit amount."
            );

            return;
        }

        BigDecimal amount;

        try {

            amount =
                    new BigDecimal(
                            amountText.trim()
                    );

        } catch (NumberFormatException e) {

            showError(
                    "Please enter a valid amount."
            );

            return;
        }

        try {

            depositWithdrawService.deposit(
                    selectedAccount.getAccountNumber(),
                    amount
            );

            showSuccess(
                    "Deposit successful!\n\n"
                            + "Account: "
                            + selectedAccount.getAccountNumber()
                            + "\n"
                            + "Amount: $"
                            + amount
            );

            loadAccounts();

        } catch (Exception e) {

            showError(
                    e.getMessage() != null
                            ? e.getMessage()
                            : "Deposit failed."
            );

            e.printStackTrace();
        }
    }

    // =========================================================
    // WITHDRAW DIALOG
    // =========================================================

    private void showWithdrawDialog() {

        if (selectedAccount == null) {

            showError(
                    "Please select an account first."
            );

            return;
        }

        Dialog<ButtonType> dialog =
                new Dialog<>();

        dialog.setTitle(
                "Withdraw Money"
        );

        dialog.setHeaderText(
                "Withdraw money from account "
                        + selectedAccount.getAccountNumber()
        );

        dialog.getDialogPane()
                .getButtonTypes()
                .addAll(
                        ButtonType.OK,
                        ButtonType.CANCEL
                );

        TextField amountField =
                new TextField();

        amountField.setPromptText(
                "Amount"
        );

        GridPane grid =
                new GridPane();

        grid.setHgap(10);

        grid.setVgap(15);

        grid.setPadding(
                new Insets(20)
        );

        grid.add(
                new Label("Account:"),
                0,
                0
        );

        grid.add(
                new Label(
                        selectedAccount.getAccountNumber()
                ),
                1,
                0
        );

        grid.add(
                new Label("Amount:"),
                0,
                1
        );

        grid.add(
                amountField,
                1,
                1
        );

        dialog.getDialogPane()
                .setContent(grid);

        dialog.showAndWait()
                .ifPresent(result -> {

                    if (result == ButtonType.OK) {

                        performWithdraw(
                                amountField.getText()
                        );
                    }
                });
    }

    // =========================================================
    // PERFORM WITHDRAW
    // =========================================================

    private void performWithdraw(
            String amountText) {

        if (selectedAccount == null) {

            showError(
                    "Please select an account first."
            );

            return;
        }

        if (amountText == null ||
                amountText.isBlank()) {

            showError(
                    "Please enter a withdrawal amount."
            );

            return;
        }

        BigDecimal amount;

        try {

            amount =
                    new BigDecimal(
                            amountText.trim()
                    );

        } catch (NumberFormatException e) {

            showError(
                    "Please enter a valid amount."
            );

            return;
        }

        try {

            depositWithdrawService.withdraw(
                    selectedAccount.getAccountNumber(),
                    amount
            );

            showSuccess(
                    "Withdrawal successful!\n\n"
                            + "Account: "
                            + selectedAccount.getAccountNumber()
                            + "\n"
                            + "Amount: $"
                            + amount
            );

            loadAccounts();

        } catch (Exception e) {

            showError(
                    e.getMessage() != null
                            ? e.getMessage()
                            : "Withdrawal failed."
            );

            e.printStackTrace();
        }
    }

    // =========================================================
    // TRANSFER DIALOG
    // =========================================================

    private void showTransferDialog() {

        if (selectedAccount == null) {

            showError(
                    "Please select an account first."
            );

            return;
        }

        Dialog<ButtonType> dialog =
                new Dialog<>();

        dialog.setTitle(
                "Transfer Money"
        );

        dialog.setHeaderText(
                "Transfer money from "
                        + selectedAccount.getAccountNumber()
                        + " to another account"
        );

        dialog.getDialogPane()
                .getButtonTypes()
                .addAll(
                        ButtonType.OK,
                        ButtonType.CANCEL
                );

        TextField recipientField =
                new TextField();

        recipientField.setPromptText(
                "Recipient account number"
        );

        TextField amountField =
                new TextField();

        amountField.setPromptText(
                "Amount"
        );

        GridPane grid =
                new GridPane();

        grid.setHgap(10);

        grid.setVgap(15);

        grid.setPadding(
                new Insets(20)
        );

        grid.add(
                new Label("From Account:"),
                0,
                0
        );

        grid.add(
                new Label(
                        selectedAccount.getAccountNumber()
                ),
                1,
                0
        );

        grid.add(
                new Label("To Account:"),
                0,
                1
        );

        grid.add(
                recipientField,
                1,
                1
        );

        grid.add(
                new Label("Amount:"),
                0,
                2
        );

        grid.add(
                amountField,
                1,
                2
        );

        dialog.getDialogPane()
                .setContent(grid);

        dialog.showAndWait()
                .ifPresent(result -> {

                    if (result == ButtonType.OK) {

                        performTransfer(
                                recipientField.getText(),
                                amountField.getText()
                        );
                    }
                });
    }

    // =========================================================
    // PERFORM TRANSFER
    // =========================================================

    private void performTransfer(
            String recipientAccountNumber,
            String amountText) {

        if (selectedAccount == null) {

            showError(
                    "Please select an account first."
            );

            return;
        }

        if (recipientAccountNumber == null ||
                recipientAccountNumber.isBlank()) {

            showError(
                    "Please enter the recipient account number."
            );

            return;
        }

        if (amountText == null ||
                amountText.isBlank()) {

            showError(
                    "Please enter the transfer amount."
            );

            return;
        }

        BigDecimal amount;

        try {

            amount =
                    new BigDecimal(
                            amountText.trim()
                    );

        } catch (NumberFormatException e) {

            showError(
                    "Please enter a valid amount."
            );

            return;
        }

        try {

            String senderAccountNumber =
                    selectedAccount.getAccountNumber();

            transferService.transfer(
                    senderAccountNumber,
                    recipientAccountNumber.trim(),
                    amount
            );

            showSuccess(
                    "Transfer successful!\n\n"
                            + "From account: "
                            + senderAccountNumber
                            + "\n"
                            + "Amount: $"
                            + amount
                            + "\n"
                            + "To account: "
                            + recipientAccountNumber.trim()
            );

            loadAccounts();

        } catch (Exception e) {

            showError(
                    e.getMessage() != null
                            ? e.getMessage()
                            : "Transfer failed."
            );

            e.printStackTrace();
        }
    }

    // =========================================================
    // CHECK SELECTED ACCOUNT
    // =========================================================

    private boolean hasSelectedAccount() {

        if (selectedAccount == null) {

            showError(
                    "Please select an account first."
            );

            return false;
        }

        return true;
    }

    // =========================================================
    // SHOW SUCCESS
    // =========================================================

    private void showSuccess(
            String message) {

        Alert alert =
                new Alert(
                        Alert.AlertType.INFORMATION
                );

        alert.setTitle(
                "Success"
        );

        alert.setHeaderText(
                "Transaction Successful"
        );

        alert.setContentText(
                message
        );

        alert.showAndWait();
    }

    // =========================================================
    // SHOW ERROR
    // =========================================================

    private void showError(
            String message) {

        Alert alert =
                new Alert(
                        Alert.AlertType.ERROR
                );

        alert.setTitle(
                "Transaction Error"
        );

        alert.setHeaderText(
                "Transaction Failed"
        );

        alert.setContentText(
                message
        );

        alert.showAndWait();
    }

    // =========================================================
    // GET ROOT
    // =========================================================

    public Parent getRoot() {

        return root;
    }
}