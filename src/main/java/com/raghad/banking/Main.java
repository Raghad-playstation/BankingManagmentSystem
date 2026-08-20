package com.raghad.banking;

import java.math.BigDecimal;
import java.util.Optional;

import com.raghad.banking.model.Account;
import com.raghad.banking.service.AccountService;
import com.raghad.banking.service.TransferService;

public class Main {

    public static void main(String[] args) {

        try {

            AccountService accountService =
                    new AccountService();

            TransferService transferService =
                    new TransferService();

            // Existing account
            String firstAccountNumber =
                    "7660892861";

            // Get the existing account
            Optional<Account> firstAccountOpt =
                    accountService.findByAccountNumber(
                            firstAccountNumber);

            if (firstAccountOpt.isEmpty()) {
                throw new IllegalStateException(
                        "First account not found.");
            }

            Account firstAccount =
                    firstAccountOpt.get();

            System.out.println(
                    "First account: "
                            + firstAccount.getAccountNumber());

            System.out.println(
                    "First account balance: $"
                            + firstAccount.getBalance());

            // Create a second account for the same user
            Long secondAccountId =
                    accountService.createAccount(
                            firstAccount.getUserId());

            Optional<Account> secondAccountOpt =
                    accountService.findByAccountId(
                            secondAccountId);

            if (secondAccountOpt.isEmpty()) {
                throw new IllegalStateException(
                        "Second account was not created.");
            }

            Account secondAccount =
                    secondAccountOpt.get();

            String secondAccountNumber =
                    secondAccount.getAccountNumber();

            System.out.println(
                    "Second account: "
                            + secondAccountNumber);

            System.out.println(
                    "Second account initial balance: $"
                            + secondAccount.getBalance());

            // Deposit $500 into the second account
            BigDecimal depositAmount =
                    new BigDecimal("500.00");

            accountService.deposit(
                    secondAccountNumber,
                    depositAmount);

            System.out.println(
                    "Deposited $"
                            + depositAmount
                            + " into second account.");

            // Transfer $200 from first account to second account
            BigDecimal transferAmount =
                    new BigDecimal("200.00");

            transferService.transfer(
                    firstAccountNumber,
                    secondAccountNumber,
                    transferAmount);

            // Get final balances
            BigDecimal firstFinalBalance =
                    accountService.getBalance(
                            firstAccountNumber);

            BigDecimal secondFinalBalance =
                    accountService.getBalance(
                            secondAccountNumber);

            System.out.println();
            System.out.println(
                    "===== TRANSFER RESULT =====");

            System.out.println(
                    "Transferred: $"
                            + transferAmount);

            System.out.println(
                    "From account: "
                            + firstAccountNumber);

            System.out.println(
                    "From account final balance: $"
                            + firstFinalBalance);

            System.out.println(
                    "To account: "
                            + secondAccountNumber);

            System.out.println(
                    "To account final balance: $"
                            + secondFinalBalance);

            System.out.println(
                    "Transfer successful!");

        } catch (Exception e) {

            System.out.println(
                    "Operation failed!");

            e.printStackTrace();
        }
    }
}