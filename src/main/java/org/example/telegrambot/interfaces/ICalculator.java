package org.example.telegrambot.interfaces;

import org.example.telegrambot.calculator.model.Payment;

import java.util.List;

public interface ICalculator {
    void setPrincipal(double principal);
    void setAnnualInterestRate(double annualInterestRate);
    void setYears(int years);
    void setDiscount(double discount);
    void calculatePayment();
    void calculateWithDiscount();
    double getTotalPayment();
    double getTotalInterest();
    List<Payment> getPaymentsSchedule();

}
