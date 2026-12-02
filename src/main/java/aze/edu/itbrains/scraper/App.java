package aze.edu.itbrains.scraper;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

public class App {
    public static void main(String[] args) {
        // Token koda yazılmır: BOT_TOKEN mühit dəyişənindən oxunur.
        String token = System.getenv("BOT_TOKEN");
        if (token == null || token.isBlank()) {
            System.err.println("❌ BOT_TOKEN mühit dəyişəni təyin olunmayıb. " +
                    "Tokeni @BotFather-dən alıb BOT_TOKEN dəyişəninə yazın.");
            System.exit(1);
        }

        // Bot istifadəçi adı istəyə görə BOT_USERNAME ilə dəyişdirilə bilər.
        String username = System.getenv().getOrDefault("BOT_USERNAME", "L7Scraping_bot");

        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(new MyBot(token.trim(), username));

            System.out.println("Bot işləməyə başladı...");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
