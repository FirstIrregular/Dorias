package com.dorias.bot;

import com.dorias.db.DatabaseManager;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.events.session.ReadyEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.build.Commands;

public class DoriasBot extends ListenerAdapter {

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
                Commands.slash("bal", "Check your Jenny balance in Dorias")
        ).queue();
    }

    @Override
    public void onSlashCommandInteraction(SlashCommandInteractionEvent event) {
        switch (event.getName()) {
            case "ping" -> event.reply("Pong! Welcome to Dorias.").queue();
            case "bal" -> {
                String userId = event.getUser().getId();
                long balance = db.getBalance(userId);
                event.reply("You currently have **" + balance + " Jenny**.").queue();
            }
        }
    }
}
