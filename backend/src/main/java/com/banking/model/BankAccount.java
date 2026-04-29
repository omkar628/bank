package com.banking.model;

import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidInputException;

public class BankAccount {
    protected double balance;

    public BankAccount(double initialBalance) {
        this.balance = initialBalance;
    }

    public void deposit(double amount) throws InvalidInputException {
        if (amount <= 0) {
            throw new InvalidInputException("Deposit amount must be strictly positive.");
        }
        this.balance += amount;
    }

    public void withdraw(double amount) throws InsufficientBalanceException, InvalidInputException {
        if (amount <= 0) {
            throw new InvalidInputException("Withdrawal amount must be strictly positive.");
        }
        if (amount > this.balance) {
            throw new InsufficientBalanceException("Insufficient balance.");
        }
        this.balance -= amount;
    }

    public double checkBalance() {
        return this.balance;
    }
}
