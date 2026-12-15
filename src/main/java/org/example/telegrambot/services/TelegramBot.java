package org.example.telegrambot.services;

import org.example.telegrambot.config.BotConfig;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;


@Component
public class TelegramBot extends TelegramLongPollingBot {
    private final BotConfig botConfig;
    private final LoanCalculationService calculationService;

    public TelegramBot(BotConfig botConfig, LoanCalculationService calculationService) {
        super(botConfig.getToken());
        this.botConfig = botConfig;
        this.calculationService = calculationService;
    }

    @Override
    public String getBotUsername() {
        return botConfig.getBotName();
    }


    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }

        long chatId = update.getMessage().getChatId();
        String messageText = update.getMessage().getText().trim();

        if (messageText.equals("/start")) {
            sendMessage(chatId, """
                    Привет! Я кредитный калькулятор.
                    Отправь параметры в формате:
                    <тип: annuity/diff> <сумма> <ставка %> <лет> [скидка]
                    
                    Пример: annuity 1000000 12.5 5 50000
                    """);
            return;
        }

        try {
            String[] parts = messageText.split("\\s+");

            if (parts.length < 4) {
                sendMessage(chatId, "Неверный формат. Нужно минимум 4 параметра: тип сумма ставка лет");
                return;
            }

            String type = parts[0];
            double principal = Double.parseDouble(parts[1]);
            double rate = Double.parseDouble(parts[2]);
            int years = Integer.parseInt(parts[3]);
            double discount = parts.length >= 5 ? Double.parseDouble(parts[4]) : 0.0;

            String result = calculationService.calculateLoan(type, principal, rate, years, discount);
            sendMessage(chatId, result);

        } catch (NumberFormatException e) {
            sendMessage(chatId, "Ошибка: сумма, ставка, срок и скидка должны быть числами (разделитель дроби — точка).");
        } catch (IllegalArgumentException e) {
            sendMessage(chatId, "Ошибка: " + e.getMessage());
        }
    }


    private void sendMessage(long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(String.valueOf(chatId)); // API требует ID чата в виде строки
        message.setText(text);

        try {
            execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }
}
