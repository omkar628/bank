package com.banking.handler;

import com.banking.dao.TransactionDAO;
import com.banking.dao.UserDAO;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidInputException;
import com.banking.model.BankAccount;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.model.User;
import com.banking.util.FileLogger;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.io.OutputStream;
import java.util.List;

public class TransactionHandlers {

    public static class BalanceHandler implements HttpHandler {
        private UserDAO userDAO = new UserDAO();

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                HandlerUtils.handleCors(exchange);
                return;
            }
            if (!"GET".equals(exchange.getRequestMethod())) {
                HandlerUtils.sendError(exchange, 405, "Method Not Allowed");
                return;
            }
            try {
                int userId = HandlerUtils.parseUserIdFromPath(exchange, "/api/balance");
                User user = userDAO.getUserById(userId);
                if (user != null) {
                    HandlerUtils.sendResponse(exchange, 200, HandlerUtils.sanitizeUser(user));
                } else {
                    HandlerUtils.sendError(exchange, 404, "User not found");
                }
            } catch (IllegalArgumentException e) {
                HandlerUtils.sendError(exchange, 400, e.getMessage());
            } catch (Exception e) {
                e.printStackTrace();
                HandlerUtils.sendError(exchange, 500, "Internal Server Error");
            }
        }
    }

    public static class DepositHandler implements HttpHandler {
        private UserDAO userDAO = new UserDAO();
        private TransactionDAO transactionDAO = new TransactionDAO();

        public static class DepositRequest {
            public int userId;
            public double amount;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                HandlerUtils.handleCors(exchange);
                return;
            }
            if (!"POST".equals(exchange.getRequestMethod())) {
                HandlerUtils.sendError(exchange, 405, "Method Not Allowed");
                return;
            }
            try {
                DepositRequest req = HandlerUtils.parseRequest(exchange, DepositRequest.class);
                if (req == null || req.userId <= 0) {
                    HandlerUtils.sendError(exchange, 400, "Valid userId is required");
                    return;
                }
                User user = userDAO.getUserById(req.userId);
                if (user == null) {
                    HandlerUtils.sendError(exchange, 404, "User not found");
                    return;
                }
                BankAccount account = new BankAccount(user.getBalance());
                account.deposit(req.amount);
                
                userDAO.updateBalance(user.getId(), account.checkBalance());
                transactionDAO.addTransaction(user.getId(), "deposit", req.amount);
                FileLogger.logTransaction("User " + user.getId() + " deposited " + req.amount);
                
                user.setBalance(account.checkBalance());
                HandlerUtils.sendResponse(exchange, 200, HandlerUtils.sanitizeUser(user));
            } catch (InvalidInputException e) {
                HandlerUtils.sendError(exchange, 400, e.getMessage());
            } catch (IllegalStateException e) {
                HandlerUtils.sendError(exchange, 400, "Invalid JSON request body");
            } catch (Exception e) {
                e.printStackTrace();
                HandlerUtils.sendError(exchange, 500, "Internal Server Error");
            }
        }
    }

    public static class WithdrawHandler implements HttpHandler {
        private UserDAO userDAO = new UserDAO();
        private TransactionDAO transactionDAO = new TransactionDAO();

        public static class WithdrawRequest {
            public int userId;
            public double amount;
            public String accountType; // "savings" or "current"
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                HandlerUtils.handleCors(exchange);
                return;
            }
            if (!"POST".equals(exchange.getRequestMethod())) {
                HandlerUtils.sendError(exchange, 405, "Method Not Allowed");
                return;
            }
            try {
                WithdrawRequest req = HandlerUtils.parseRequest(exchange, WithdrawRequest.class);
                if (req == null || req.userId <= 0) {
                    HandlerUtils.sendError(exchange, 400, "Valid userId is required");
                    return;
                }
                User user = userDAO.getUserById(req.userId);
                if (user == null) {
                    HandlerUtils.sendError(exchange, 404, "User not found");
                    return;
                }
                
                // Using polymorphism based on input or just default BankAccount
                BankAccount account;
                if ("savings".equalsIgnoreCase(req.accountType)) {
                    account = new SavingsAccount(user.getBalance());
                } else if ("current".equalsIgnoreCase(req.accountType)) {
                    account = new com.banking.model.CurrentAccount(user.getBalance());
                } else {
                    account = new BankAccount(user.getBalance());
                }

                account.withdraw(req.amount);
                
                userDAO.updateBalance(user.getId(), account.checkBalance());
                transactionDAO.addTransaction(user.getId(), "withdraw", req.amount);
                FileLogger.logTransaction("User " + user.getId() + " withdrew " + req.amount);
                
                user.setBalance(account.checkBalance());
                HandlerUtils.sendResponse(exchange, 200, HandlerUtils.sanitizeUser(user));
            } catch (InsufficientBalanceException | InvalidInputException e) {
                HandlerUtils.sendError(exchange, 400, e.getMessage());
            } catch (IllegalStateException e) {
                HandlerUtils.sendError(exchange, 400, "Invalid JSON request body");
            } catch (Exception e) {
                e.printStackTrace();
                HandlerUtils.sendError(exchange, 500, "Internal Server Error");
            }
        }
    }

    public static class HistoryHandler implements HttpHandler {
        private TransactionDAO transactionDAO = new TransactionDAO();

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                HandlerUtils.handleCors(exchange);
                return;
            }
            if (!"GET".equals(exchange.getRequestMethod())) {
                HandlerUtils.sendError(exchange, 405, "Method Not Allowed");
                return;
            }
            try {
                int userId = HandlerUtils.parseUserIdFromPath(exchange, "/api/transactions");
                
                List<Transaction> transactions = transactionDAO.getTransactionsByUserId(userId);
                HandlerUtils.sendResponse(exchange, 200, transactions);
            } catch (IllegalArgumentException e) {
                HandlerUtils.sendError(exchange, 400, e.getMessage());
            } catch (Exception e) {
                e.printStackTrace();
                HandlerUtils.sendError(exchange, 500, "Internal Server Error");
            }
        }
    }

    public static class ExportHandler implements HttpHandler {
        private TransactionDAO transactionDAO = new TransactionDAO();
        private UserDAO userDAO = new UserDAO();

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                HandlerUtils.handleCors(exchange);
                return;
            }
            if (!"GET".equals(exchange.getRequestMethod())) {
                HandlerUtils.sendError(exchange, 405, "Method Not Allowed");
                return;
            }
            try {
                int userId = HandlerUtils.parseUserIdFromPath(exchange, "/api/export");
                
                List<Transaction> transactions = transactionDAO.getTransactionsByUserId(userId);
                
                // Using Java File Handling to write transactions to a CSV file
                String filename = "export_user_" + userId + ".csv";
                File file = new File(filename);
                try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                    writer.println("Transaction ID,Type,Amount,Date");
                    for (Transaction tx : transactions) {
                        writer.println(tx.getId() + "," + tx.getType() + "," + tx.getAmount() + "," + tx.getDate());
                    }
                }
                
                // Send the file over HTTP so user can download it
                exchange.getResponseHeaders().set("Content-Type", "text/csv");
                exchange.getResponseHeaders().set("Content-Disposition", "attachment; filename=\"" + filename + "\"");
                exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
                
                byte[] fileBytes = Files.readAllBytes(file.toPath());
                exchange.sendResponseHeaders(200, fileBytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(fileBytes);
                }
                
                // Clean up the temporary file on server
                file.delete();
            } catch (IllegalArgumentException e) {
                HandlerUtils.sendError(exchange, 400, e.getMessage());
            } catch (Exception e) {
                e.printStackTrace();
                HandlerUtils.sendError(exchange, 500, "Internal Server Error");
            }
        }
    }
}
