package org.example.telegrambot.services;

import org.example.telegrambot.calculator.AnnuityCalculator;
import org.example.telegrambot.calculator.DifferentiatedCalculator;
import org.example.telegrambot.calculator.abstracts.Calculator;
import org.example.telegrambot.calculator.model.Payment;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class LoanCalculationService {


    public String calculateLoan(String type, double principal, double rate, int years, double discount) {

        Calculator calculator = createCalculator(type);

        calculator.setPrincipal(principal);
        calculator.setAnnualInterestRate(rate);
        calculator.setYears(years);
        calculator.setDiscount(discount);

        if (discount > 0) {
            calculator.calculateWithDiscount();
        } else {
            calculator.calculatePayment();
        }

        return formatResponse(type, calculator);
    }


    private Calculator createCalculator(String type) {
        return switch (type.toLowerCase()) {
            case "diff" -> new DifferentiatedCalculator();
            case "annuity" -> new AnnuityCalculator();
            default -> throw new IllegalArgumentException("Неизвестный тип платежа. Используйте annuity или diff.");
        };
    }


    private String formatResponse(String type, Calculator calculator) {
        List<Payment> schedule = calculator.getPaymentsSchedule();


        StringBuilder sb = new StringBuilder();

        String typeName = type.equalsIgnoreCase("diff") ? "Дифференцированный" : "Аннуитетный";
        sb.append("Результат расчёта (").append(typeName).append("):\n");

        sb.append(String.format("💰 Общая сумма выплат: %.2f\n", calculator.getTotalPayment()));
        sb.append(String.format("📈 Переплата по процентам: %.2f\n\n", calculator.getTotalInterest()));
        sb.append("График (первые 12 мес.):\n");

        // В Telegram одно сообщение не может быть длиннее 4096 символов.
        schedule.stream().limit(12).forEach(p ->
                sb.append(String.format("Мес. %d: %.2f (долг: %.2f, %%: %.2f)\n",
                        p.getMonth(), p.getTotalPayment(), p.getPrincipalPayment(), p.getInterestPayment()))
        );

        // Если месяцев больше 12, дописываем в конце, сколько ещё осталось
        if (schedule.size() > 12) {
            sb.append("... и ещё ").append(schedule.size() - 12).append(" мес.");
        }

        return sb.toString();
    }
}
