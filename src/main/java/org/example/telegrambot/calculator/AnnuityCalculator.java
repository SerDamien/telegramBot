package org.example.telegrambot.calculator;

import org.example.telegrambot.calculator.abstracts.Calculator;
import org.example.telegrambot.calculator.model.Payment;

import java.util.ArrayList;
import java.util.List;

public class AnnuityCalculator extends Calculator {
    @Override
    protected List<Payment> buildSchedule(double initialPrincipal, double monthlyRate, int totalMonths) {
        List<Payment> schedule = new ArrayList<>(totalMonths);
        double monthlyPayment;

        if (monthlyRate == 0) {
            monthlyPayment = initialPrincipal / totalMonths;
        } else {
            double factor = Math.pow(1 + monthlyRate, totalMonths);
            monthlyPayment = initialPrincipal * (monthlyRate * factor) / (factor - 1);
        }

        double remainingBalance = initialPrincipal;

        for (int month = 1; month <= totalMonths; month++) {
            double interestPayment = remainingBalance * monthlyRate;
            double principalPayment = monthlyPayment - interestPayment;
            remainingBalance -= principalPayment;

            schedule.add(new Payment(month, principalPayment, interestPayment));
        }

        return schedule;
    }
}


