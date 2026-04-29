package com.banking.model;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidInputException;

public class SavingsAccount extends BankAccount {
    private static final double MINIMUM_BALANCE = 500.0;

    public SavingsAccount(double initialBalance) {
        super(initialBalance);
    }

    @Override
    public void withdraw(double amount) throws InsufficientBalanceException, InvalidInputException {
        if (amount <= 0) {
            throw new InvalidInputException("Withdrawal amount must be strictly positive.");
        }
        if ((this.balance - amount) < MINIMUM_BALANCE) {
            throw new InsufficientBalanceException("Cannot withdraw. Minimum balance of " + MINIMUM_BALANCE + " must be maintained in Savings Account.");
        }
        this.balance -= amount;
    }
}
