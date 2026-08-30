package com.sorting;

import com.sorting.ui.ConsoleMenu;

/**
 * Точка входа в приложение.
 */
public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && "--test".equalsIgnoreCase(args[0])) {
            TestRunner.runAllTests();
            return;
        }
        ConsoleMenu menu = new ConsoleMenu();
        menu.start();
    }
}
