package com.dorias.games;

import java.util.concurrent.ThreadLocalRandom;

public class SlotMachine {
    private static final String[] SYMBOLS = {"🍒", "🍋", "🔔", "💎", "7️⃣"};

    public record SpinResult(String reel1, String reel2, String reel3, long multiplier) {}

    public static SpinResult spin() {
        String r1 = randomSymbol();
        String r2 = randomSymbol();
        String r3 = randomSymbol();

        long multiplier = 0;
        if (r1.equals(r2) && r2.equals(r3)) {
            multiplier = r1.equals("7️⃣") ? 10 : 5;
        } else if (r1.equals(r2) || r2.equals(r3) || r1.equals(r3)) {
            multiplier = 2;
        }

        return new SpinResult(r1, r2, r3, multiplier);
    }

    private static String randomSymbol() {
        return SYMBOLS[ThreadLocalRandom.current().nextInt(SYMBOLS.length)];
    }
}
