package com.banking.model;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidInputException;

public class CurrentAccount extends BankAccount {
    private static final double OVERDRAFT_LIMIT = 1000.0;

    public CurrentAccount(double initialBalance) {
        super(initialBalance);
    }

    @Override
    public void withdraw(double amount) throws InsufficientBalanceException, InvalidInputException {
        if (amount <= 0) {
            throw new InvalidInputException("Withdrawal amount must be strictly positive.");
        }
        if ((this.balance - amount) < -OVERDRAFT_LIMIT) {
            throw new InsufficientBalanceException("Cannot withdraw. Overdraft limit of " + OVERDRAFT_LIMIT + " exceeded.");
        }
        this.balance -= amount;
    }
}
