package com.dorias.bot;

import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.events.session.ReadyEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.interactions.commands.build.Commands;

public class DoriasBot extends ListenerAdapter{
    public static void main(String[] args){
        String token = System.getenv("DISCORD_BOT_TOKEN");
        if(token == null ||token.isBlank()){
            System.err.println("Error: DISCORD_BOT_TOKEN is not set");
            System.exit(1);
        }
        JDABuilder.createDefault(token)
        .setActivity(Activity.playing("in Dorias"))
        .addEventListeners(new DoriasBot())
        .build();
    }
    @Override
        public void onReady(ReadyEvent event) {
            System.out.println("Dorias is online as " + event.getJDA().getSelfUser().getAsTag());
            event.getJDA().updateCommands().addCommands(
                            Commands.slash("ping", "Check if the Dorias bot is awake")
                    ).queue();
        }

    @Override
        public void onSlashCommandInteraction(SlashCommandInteractionEvent event) {
            if (event.getName().equals("ping")) {
                event.reply("Pong! Welcome to Dorias.").queue();
            }
        }
}
