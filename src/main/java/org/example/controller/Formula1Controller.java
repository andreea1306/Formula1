package org.example.controller;

import org.example.service.Formula1Service;
import java.util.Scanner;

public class Formula1Controller {
    private final Formula1Service service;

    public Formula1Controller() {
        this.service = new Formula1Service();
    }

    public void run(){

        // Cerinta 1: Load & Print
        System.out.println("--- TASK 1 ---");
        service.loadData();
        service.printAllFahrer();

        // Cerinta 2: Filter Input
        System.out.println("\n--- TASK 2 ---");
        Scanner scanner = new Scanner(System.in); //pregatim citirea
        System.out.print("Input team: ");
        String t = scanner.nextLine();
        service.filterByTeam(t);

        // Cerinta 3 & 4: Sort & Write
        System.out.println("\n--- TASK 3 & 4 ---");
        service.getSortedFahrer().forEach(System.out::println); // Printam doar sa vedem
        service.writeSortedFahrerToFile();

        // Cerinta 5: Calc Points
        System.out.println("\n--- TASK 5 ---");
        service.calculateEventPoints();

        // Cerinta 6: Ranking
        System.out.println("\n--- TASK 6 ---");
        service.printTop5Ranking();

        // Cerinta 7: Report
        System.out.println("\n--- TASK 7 ---");
        service.generateReport();



    }
}
