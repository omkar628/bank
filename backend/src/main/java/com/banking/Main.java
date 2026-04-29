package com.banking;

import com.banking.handler.AuthHandlers;
import com.banking.handler.TransactionHandlers;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {
    public static void main(String[] args) throws IOException {
        int port = resolvePort();
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Register endpoints
        server.createContext("/api/register", new AuthHandlers.RegisterHandler());
        server.createContext("/api/login", new AuthHandlers.LoginHandler());
        server.createContext("/api/balance", new TransactionHandlers.BalanceHandler());
        server.createContext("/api/deposit", new TransactionHandlers.DepositHandler());
        server.createContext("/api/withdraw", new TransactionHandlers.WithdrawHandler());
        server.createContext("/api/transactions", new TransactionHandlers.HistoryHandler());
        server.createContext("/api/export", new TransactionHandlers.ExportHandler());

        server.setExecutor(null); // default executor
        server.start();

        System.out.println("Banking server started on port " + port);
    }

    private static int resolvePort() {
        String portValue = System.getenv("BANK_SERVER_PORT");
        if (portValue == null || portValue.isBlank()) {
            portValue = System.getenv("PORT");
        }

        if (portValue == null || portValue.isBlank()) {
            return 8080;
        }

        try {
            return Integer.parseInt(portValue.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid server port: " + portValue, e);
        }
    }
}
