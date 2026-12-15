package org.example.telegrambot.calculator;

import org.example.telegrambot.calculator.abstracts.Calculator;
import org.example.telegrambot.calculator.model.Payment;

import java.util.ArrayList;
import java.util.List;

public class DifferentiatedCalculator extends Calculator {
    @Override
    protected List<Payment> buildSchedule(double initialPrincipal, double monthlyRate, int totalMonths) {
        List<Payment> schedule = new ArrayList<>(totalMonths);
        double fixedPrincipalPayment = initialPrincipal / totalMonths;
        double remainingBalance = initialPrincipal;

        for (int month = 1; month <= totalMonths; month++) {
            double interestPayment = remainingBalance * monthlyRate;
            remainingBalance -= fixedPrincipalPayment;

            schedule.add(new Payment(month, fixedPrincipalPayment, interestPayment));
        }

        return schedule;
    }
}
