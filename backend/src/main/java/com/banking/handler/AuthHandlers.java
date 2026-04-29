package com.banking.handler;

import com.banking.dao.UserDAO;
import com.banking.model.User;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;

public class AuthHandlers {

    public static class RegisterHandler implements HttpHandler {
        private UserDAO userDAO = new UserDAO();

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
                User userReq = HandlerUtils.parseRequest(exchange, User.class);
                if (userReq == null || userReq.getName() == null || userReq.getAccountNumber() == null || userReq.getPassword() == null) {
                    HandlerUtils.sendError(exchange, 400, "Missing required fields");
                    return;
                }
                if (userDAO.getUserByAccountNumber(userReq.getAccountNumber()) != null) {
                    HandlerUtils.sendError(exchange, 400, "Account number already exists");
                    return;
                }
                userReq.setBalance(0.0);
                User createdUser = userDAO.createUser(userReq);
                HandlerUtils.sendResponse(exchange, 201, HandlerUtils.sanitizeUser(createdUser));
            } catch (IllegalStateException e) {
                HandlerUtils.sendError(exchange, 400, "Invalid JSON request body");
            } catch (Exception e) {
                e.printStackTrace();
                HandlerUtils.sendError(exchange, 500, "Internal Server Error");
            }
        }
    }

    public static class LoginHandler implements HttpHandler {
        private UserDAO userDAO = new UserDAO();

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
                User userReq = HandlerUtils.parseRequest(exchange, User.class);
                if (userReq == null || userReq.getAccountNumber() == null || userReq.getPassword() == null) {
                    HandlerUtils.sendError(exchange, 400, "Missing account number or password");
                    return;
                }
                User user = userDAO.getUserByAccountNumber(userReq.getAccountNumber());
                if (user != null && user.getPassword().equals(userReq.getPassword())) {
                    HandlerUtils.sendResponse(exchange, 200, HandlerUtils.sanitizeUser(user));
                } else {
                    HandlerUtils.sendError(exchange, 401, "Invalid credentials");
                }
            } catch (IllegalStateException e) {
                HandlerUtils.sendError(exchange, 400, "Invalid JSON request body");
            } catch (Exception e) {
                e.printStackTrace();
                HandlerUtils.sendError(exchange, 500, "Internal Server Error");
            }
        }
    }
}
