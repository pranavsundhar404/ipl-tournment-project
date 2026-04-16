package com.ipl;

import com.ipl.ui.LoginUI;
import com.ipl.util.DatabaseHelper;

public class MainApp {
    public static void main(String[] args) {
        System.out.println("=== Cricket Tournament Manager ===");
        DatabaseHelper.initializeDatabase();
        LoginUI.main(args);
    }
}
