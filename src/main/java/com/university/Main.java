package com.university;

import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        try (Connection ignored = DBConnection.get()) {
            System.out.println("✅ Connected");
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }
        new ConsoleMenu().run();
    }
}
