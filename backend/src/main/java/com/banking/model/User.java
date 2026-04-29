package com.banking.model;

public class User {
    private int id;
    private String name;
    private String accountNumber;
    private double balance;
    private String password;

    public User() {}

    public User(int id, String name, String accountNumber, double balance, String password) {
        this.id = id;
        this.name = name;
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.password = password;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
