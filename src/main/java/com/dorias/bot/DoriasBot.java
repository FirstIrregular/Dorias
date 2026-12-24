package com.dorias.bot;
import com.dorias.games.SlotMachine;

import com.dorias.db.DatabaseManager;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.session.ReadyEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.OptionType;

import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

public class DoriasBot extends ListenerAdapter {

    private static final long WORK_COOLDOWN_SECONDS = 60; // Change to 3600 for 1 hour later
    private final DatabaseManager db;

    public DoriasBot(DatabaseManager db) {
        this.db = db;
    }

    public static void main(String[] args) {
        String token = System.getenv("DISCORD_BOT_TOKEN");
        if (token == null || token.isBlank()) {
            System.err.println("Error: DISCORD_BOT_TOKEN is not set");
            System.exit(1);
        }

        DatabaseManager db = new DatabaseManager();

        JDABuilder.createDefault(token)
                .setActivity(Activity.playing("in Dorias"))
                .addEventListeners(new DoriasBot(db))
                .build();
    }

    @Override
    public void onReady(ReadyEvent event) {
        System.out.println("Dorias is online as " + event.getJDA().getSelfUser().getAsTag());

        event.getJDA().updateCommands().addCommands(
                Commands.slash("ping", "Check if the Dorias bot is awake"),
                Commands.slash("bal", "Check your Jenny balance in Dorias"),
                Commands.slash("work", "Work around Dorias to earn some Jenny")
        ).queue();

        event.getJDA().updateCommands().addCommands(
                        Commands.slash("ping", "Check if the Dorias bot is awake"),
                        Commands.slash("bal", "Check your Jenny balance in Dorias"),
                        Commands.slash("work", "Work around Dorias to earn some Jenny"),
                        Commands.slash("slots", "Spin the Dorias slot machine")
                                .addOption(OptionType.INTEGER, "bet", "Amount of Jenny to bet", true)
        ).queue();
    }

    @Override
    public void onSlashCommandInteraction(SlashCommandInteractionEvent event) {
        String userId = event.getUser().getId();

        switch (event.getName()) {
            case "ping" -> event.reply("Pong! Welcome to Dorias.").queue();

            case "bal" -> {
                long balance = db.getBalance(userId);
                event.reply("You currently have **" + balance + " Jenny**.").queue();
            }

            case "work" -> {
                long now = Instant.now().getEpochSecond();
                long lastWork = db.getLastWorkEpoch(userId);
                long remaining = (lastWork + WORK_COOLDOWN_SECONDS) - now;

                if (remaining > 0) {
                    event.reply("Take a breather! You can work again in **" + remaining + " seconds**.")
                            .setEphemeral(true)
                            .queue();
                    return;
                }

                long earned = ThreadLocalRandom.current().nextLong(100, 301);
                db.addBalance(userId, earned);
                db.setLastWorkEpoch(userId, now);
                long newBalance = db.getBalance(userId);

                event.reply("You hustled around Dorias and earned **" + earned + " Jenny**! New balance: **" + newBalance + " Jenny**.")
                        .queue();
            }

            case "slots" -> {
                            long bet = event.getOption("bet").getAsLong();
                            if (bet <= 0) {
                                event.reply("You need to bet at least **1 Jenny**.")
                                        .setEphemeral(true)
                                        .queue();
                                return;
                            }

                            long balance = db.getBalance(userId);
                            if (bet > balance) {
                                event.reply("Not enough Jenny! You only have **" + balance + " Jenny**.")
                                        .setEphemeral(true)
                                        .queue();
                                return;
                            }

                            SlotMachine.SpinResult result = SlotMachine.spin();
                            String display = String.format("[ %s | %s | %s ]", result.reel1(), result.reel2(), result.reel3());

                            if (result.multiplier() > 0) {
                                long payout = bet * result.multiplier();
                                long netGain = payout - bet;
                                db.addBalance(userId, netGain);
                                long newBalance = db.getBalance(userId);
                                event.reply(display + "\nYou won **" + payout + " Jenny** (**" + result.multiplier() + "x**)! New balance: **" + newBalance + " Jenny**.")
                                        .queue();
                            } else {
                                db.addBalance(userId, -bet);
                                long newBalance = db.getBalance(userId);
                                event.reply(display + "\nNo match—you lost **" + bet + " Jenny**. New balance: **" + newBalance + " Jenny**.")
                                        .queue();
                            }
                        }
        }
    }
}
