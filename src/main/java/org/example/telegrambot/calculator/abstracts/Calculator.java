package org.example.telegrambot.calculator.abstracts;

import lombok.Getter;
import lombok.Setter;
import org.example.telegrambot.interfaces.ICalculator;
import org.example.telegrambot.calculator.model.Payment;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Calculator implements ICalculator {
    @Setter
    @Getter
    private double principal;
    @Setter
    @Getter
    private double annualInterestRate;
    @Setter
    @Getter
    private int years;
    @Setter
    @Getter
    private double discount;

    private List<Payment> payments = new ArrayList<>();

    // Общие шаги подготовки вынесены в базовый класс
    public final void calculatePayment() {
        runCalculation(principal);
    }

    public final void calculateWithDiscount() {
        double discountedPrincipal = Math.max(0, principal - discount);
        runCalculation(discountedPrincipal);
    }

    private void runCalculation(double initialPrincipal) {
        int totalMonths = years * 12;
        if (initialPrincipal <= 0 || totalMonths <= 0) {
            this.payments = Collections.emptyList();
            return;
        }
        double monthlyRate = annualInterestRate / 12.0 / 100.0;
        this.payments = buildSchedule(initialPrincipal, monthlyRate, totalMonths);
    }

    // Единственный метод, который должны реализовать наследники
    protected abstract List<Payment> buildSchedule(double initialPrincipal, double monthlyRate, int totalMonths);

    public double getTotalPayment() {
        return payments.stream().mapToDouble(Payment::getTotalPayment).sum();
    }

    public double getTotalInterest() {
        return payments.stream().mapToDouble(Payment::getInterestPayment).sum();
    }

    public List<Payment> getPaymentsSchedule() {
        return Collections.unmodifiableList(payments);
    }


}

