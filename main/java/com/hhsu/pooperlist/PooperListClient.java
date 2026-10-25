package com.hhsu.pooperlist;

import com.hhsu.pooperlist.configs.PooperListConfig;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;

public class PooperListClient implements ClientModInitializer {

    int msgTick = -1;
    int kickTick = -1;
    ArrayList<Component> compsToSend = new ArrayList<>();
    ArrayList<String> kixToKick = new ArrayList<>();


    @Override
    public void onInitializeClient() {

        PooperListConfig.load();


        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommands.literal("pooperlist").then(ClientCommands.literal("autokick")
                .executes(context -> {

                    PooperListConfig.CONFIG.autoKick = !PooperListConfig.CONFIG.autoKick;
                    PooperListConfig.save();
                    if (PooperListConfig.CONFIG.autoKick) {
                        Minecraft.getInstance().player.sendSystemMessage(Component.literal("[POOP]").withStyle(ChatFormatting.GREEN)
                            .append(Component.literal(" Autokick Enabled!").withStyle(ChatFormatting.WHITE)));
                    }
                    else {
                        Minecraft.getInstance().player.sendSystemMessage(Component.literal("[POOP]").withStyle(ChatFormatting.GREEN)
                                .append(Component.literal(" Autokick Disabled!").withStyle(ChatFormatting.WHITE)));
                    }

                    return 1;

            })))
        );

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommands.literal("pooperlist").then(ClientCommands.literal("kickmessage")
                .then(ClientCommands.literal("set").then(ClientCommands.argument("reason", StringArgumentType.greedyString())
                    .executes(context -> {

                        String text = StringArgumentType.getString(context, "reason");
                        PooperListConfig.CONFIG.kickMessage = text;
                        PooperListConfig.save();

                        Minecraft.getInstance().player.sendSystemMessage(Component.literal("[POOP]").withStyle(ChatFormatting.GREEN)
                            .append(Component.literal(" Your current kick message is: ").withStyle(ChatFormatting.GRAY))
                            .append(Component.literal(PooperListConfig.CONFIG.kickMessage).withStyle(ChatFormatting.WHITE)));

                        return 1;

            })))))
        );
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommands.literal("pooperlist").then(ClientCommands.literal("kickmessage")
                .then(ClientCommands.literal("clear")
                    .executes(context -> {

                        PooperListConfig.CONFIG.kickMessage = "";
                        PooperListConfig.save();

                        Minecraft.getInstance().player.sendSystemMessage(Component.literal("[POOP]").withStyle(ChatFormatting.GREEN)
                            .append(Component.literal(" Kick message cleared!").withStyle(ChatFormatting.WHITE)));

                        return 1;

            }))))
        );
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommands.literal("pooperlist").then(ClientCommands.literal("kickmessage")
                .then(ClientCommands.literal("view")
                    .executes(context -> {

                        if (!PooperListConfig.CONFIG.kickMessage.isEmpty()) {
                            Minecraft.getInstance().player.sendSystemMessage(Component.literal("[POOP]").withStyle(ChatFormatting.GREEN)
                                .append(Component.literal(" Your current kick message is: ").withStyle(ChatFormatting.GRAY))
                                .append(Component.literal(PooperListConfig.CONFIG.kickMessage).withStyle(ChatFormatting.WHITE)));
                        }
                        else {
                            Minecraft.getInstance().player.sendSystemMessage(Component.literal("[POOP]").withStyle(ChatFormatting.GREEN)
                                .append(Component.literal(" Add a kick message you lil Pooper!").withStyle(ChatFormatting.WHITE)));
                        }

                        return 1;

            }))))
        );


        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommands.literal("pooperlist").then(ClientCommands.literal("add")
                .then(ClientCommands.argument("username", StringArgumentType.word()).then(ClientCommands.argument("reason", StringArgumentType.greedyString())
                    .executes(context -> {
                        String word = StringArgumentType.getString(context, "username").toLowerCase();
                        String text = StringArgumentType.getString(context, "reason");

                        if (PooperListConfig.CONFIG.poopers.contains(word)) {
                            Minecraft.getInstance().player.sendSystemMessage(Component.literal("[POOP]").withStyle(ChatFormatting.GREEN)
                                .append(Component.literal(" Player ").withStyle(ChatFormatting.GRAY))
                                .append(Component.literal(word).withStyle(ChatFormatting.AQUA).withStyle(ChatFormatting.BOLD))
                                .append(Component.literal( " is already a Pooper!").withStyle(ChatFormatting.GRAY)));
                            return 1;
                        }

                        PooperListConfig.CONFIG.poopers.add(word);
                        PooperListConfig.CONFIG.reasons.add(text);
                        PooperListConfig.save();

                        Minecraft.getInstance().player.sendSystemMessage(Component.literal("[POOP]").withStyle(ChatFormatting.GREEN)
                            .append(Component.literal(" Player ").withStyle(ChatFormatting.GRAY))
                            .append(Component.literal(word).withStyle(ChatFormatting.AQUA).withStyle(ChatFormatting.BOLD))
                            .append(Component.literal( " added with reason: ").withStyle(ChatFormatting.GRAY))
                            .append(Component.literal(text).withStyle(ChatFormatting.WHITE))
                            .append(Component.literal("!").withStyle(ChatFormatting.GRAY)));

                        return 1;
            })))))
        );
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommands.literal("pooperlist").then(ClientCommands.literal("add")
                .then(ClientCommands.argument("username", StringArgumentType.word())
                    .executes(context -> {
                        String word = StringArgumentType.getString(context, "username").toLowerCase();
                        String text = "no reason given";

                        if (PooperListConfig.CONFIG.poopers.contains(word)) {
                            Minecraft.getInstance().player.sendSystemMessage(Component.literal("[POOP]").withStyle(ChatFormatting.GREEN)
                                    .append(Component.literal(" Player ").withStyle(ChatFormatting.GRAY))
                                    .append(Component.literal(word).withStyle(ChatFormatting.AQUA).withStyle(ChatFormatting.BOLD))
                                    .append(Component.literal( " is already a Pooper!").withStyle(ChatFormatting.GRAY)));
                            return 1;
                        }

                        PooperListConfig.CONFIG.poopers.add(word);
                        PooperListConfig.CONFIG.reasons.add(text);
                        PooperListConfig.save();

                        Minecraft.getInstance().player.sendSystemMessage(Component.literal("[POOP]").withStyle(ChatFormatting.GREEN)
                                .append(Component.literal(" Player ").withStyle(ChatFormatting.GRAY))
                                .append(Component.literal(word).withStyle(ChatFormatting.AQUA).withStyle(ChatFormatting.BOLD))
                                .append(Component.literal( " added with reason: ").withStyle(ChatFormatting.GRAY))
                                .append(Component.literal(text).withStyle(ChatFormatting.WHITE))
                                .append(Component.literal("!").withStyle(ChatFormatting.GRAY)));

                        return 1;
                    }))))
        );

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommands.literal("pooperlist").then(ClientCommands.literal("remove")
                .then(ClientCommands.argument("username", StringArgumentType.word())
                    .executes(context -> {
                        String word = StringArgumentType.getString(context, "username").toLowerCase();

                        if (!PooperListConfig.CONFIG.poopers.contains(word)) {
                            Minecraft.getInstance().player.sendSystemMessage(Component.literal("[POOP]").withStyle(ChatFormatting.GREEN)
                                .append(Component.literal(" Player ").withStyle(ChatFormatting.GRAY))
                                .append(Component.literal(word).withStyle(ChatFormatting.AQUA).withStyle(ChatFormatting.BOLD))
                                .append(Component.literal( " is not a Pooper!").withStyle(ChatFormatting.GRAY)));
                            return 1;
                        }

                        int index = PooperListConfig.CONFIG.poopers.indexOf(word);
                        PooperListConfig.CONFIG.poopers.remove(index);
                        PooperListConfig.CONFIG.reasons.remove(index);

                        PooperListConfig.save();

                        Minecraft.getInstance().player.sendSystemMessage(Component.literal("[POOP]").withStyle(ChatFormatting.GREEN)
                            .append(Component.literal(" Player ").withStyle(ChatFormatting.GRAY))
                            .append(Component.literal(word).withStyle(ChatFormatting.AQUA).withStyle(ChatFormatting.BOLD))
                            .append(Component.literal( " removed from Pooper List!").withStyle(ChatFormatting.GRAY)));

                        return 1;
            }))))
        );

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommands.literal("pooperlist").then(ClientCommands.literal("list")
                .then(ClientCommands.argument("page", IntegerArgumentType.integer())
                    .executes(context -> {

                        int page = IntegerArgumentType.getInteger(context, "page");

                        if (page < 1) {
                            Minecraft.getInstance().player.sendSystemMessage(Component.literal("[POOP]").withStyle(ChatFormatting.GREEN)
                                .append(Component.literal(" Enter a valid page number").withStyle(ChatFormatting.GRAY)));
                            return 1;
                        }

                        if (PooperListConfig.CONFIG.poopers.size() < page * 10 - 9) {
                            Minecraft.getInstance().player.sendSystemMessage(Component.literal("[POOP]").withStyle(ChatFormatting.GREEN)
                                .append(Component.literal(" This page does not exist, add more Poopers!").withStyle(ChatFormatting.GRAY)));
                            return 1;
                        }


                        Minecraft.getInstance().player.sendSystemMessage(Component.literal("[").withStyle(ChatFormatting.GRAY));

                        for (int x = 0; x < 10; x++) {
                            if (PooperListConfig.CONFIG.poopers.size() - 1 < x + page * 10 - 10) {
                                break;
                            }
                            Minecraft.getInstance().player.sendSystemMessage(Component.literal("   " + (x + page * 10 - 9) +  ".  ").withStyle(ChatFormatting.GRAY)
                                .append(Component.literal(PooperListConfig.CONFIG.poopers.get(x + page * 10 - 10)).withStyle(ChatFormatting.AQUA).withStyle(ChatFormatting.BOLD))
                                .append(Component.literal("  for reason: ").withStyle(ChatFormatting.GRAY))
                                .append(Component.literal(PooperListConfig.CONFIG.reasons.get(x + page * 10 - 10)).withStyle(ChatFormatting.WHITE)));
                        }

                        Minecraft.getInstance().player.sendSystemMessage(Component.literal("[").withStyle(ChatFormatting.GRAY));

                        return 1;

            }))))
        );
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommands.literal("pooperlist").then(ClientCommands.literal("list")
                .executes(context -> {

                    int page = 1;

                    if (page < 1) {
                        Minecraft.getInstance().player.sendSystemMessage(Component.literal("[POOP] Enter a valid page number"));
                        return 1;
                    }

                    if (PooperListConfig.CONFIG.poopers.size() < page * 10 - 9) {
                        Minecraft.getInstance().player.sendSystemMessage(Component.literal("[POOP] This page does not exist, add more Poopers!"));
                        return 1;
                    }


                    Minecraft.getInstance().player.sendSystemMessage(Component.literal("[").withStyle(ChatFormatting.GRAY));

                    for (int x = 0; x < 10; x++) {
                        if (PooperListConfig.CONFIG.poopers.size() - 1 < x + page * 10 - 10) {
                            break;
                        }
                        Minecraft.getInstance().player.sendSystemMessage(Component.literal("   " + (x + page * 10 - 9) +  ".  ").withStyle(ChatFormatting.GRAY)
                                .append(Component.literal(PooperListConfig.CONFIG.poopers.get(x + page * 10 - 10)).withStyle(ChatFormatting.AQUA).withStyle(ChatFormatting.BOLD))
                                .append(Component.literal("  for reason: ").withStyle(ChatFormatting.GRAY))
                                .append(Component.literal(PooperListConfig.CONFIG.reasons.get(x + page * 10 - 10)).withStyle(ChatFormatting.WHITE)));
                    }

                    Minecraft.getInstance().player.sendSystemMessage(Component.literal("]").withStyle(ChatFormatting.GRAY));

                    return 1;

            })))
        );

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommands.literal("ppl")
                .then(ClientCommands.argument("args", StringArgumentType.greedyString())
                    .executes(context -> {
                        String text = StringArgumentType.getString(context, "args");

                        Minecraft.getInstance().getConnection().sendCommand("pooperlist " + text);

                        return 1;

            })))
        );


        ClientReceiveMessageEvents.ALLOW_GAME.register((message, isOverlay) -> {


            if (message.getString(14).equals("Party Finder >") && message.getString().contains("joined the dungeon group!")) {
                for (int x = 0; x < PooperListConfig.CONFIG.poopers.size(); x++) {
                    if (message.getString().substring(15).toLowerCase().startsWith(PooperListConfig.CONFIG.poopers.get(x))) {
                        msgTick = 0;
                        compsToSend.add(Component.literal("[POOP]").withStyle(ChatFormatting.GREEN)
                                .append(Component.literal(" Player ").withStyle(ChatFormatting.GRAY))
                                .append(Component.literal(PooperListConfig.CONFIG.poopers.get(x)).withStyle(ChatFormatting.AQUA).withStyle(ChatFormatting.BOLD))
                                .append(Component.literal( " is a Pooper! With reason: ").withStyle(ChatFormatting.GRAY))
                                .append(Component.literal(PooperListConfig.CONFIG.reasons.get(x)).withStyle(ChatFormatting.WHITE))
                                .append(Component.literal("!").withStyle(ChatFormatting.GRAY)));
                        kixToKick.add(PooperListConfig.CONFIG.poopers.get(x));
                        kickTick = 0;
                    }
                }
            }

            if (message.getString(13).equals("Party Leader:") || message.getString(14).equals("Party Members:") || message.getString(17).equals("Party Moderators:")) {
                for (int x = 0; x < PooperListConfig.CONFIG.poopers.size(); x++) {
                    if (message.getString().toLowerCase().contains(PooperListConfig.CONFIG.poopers.get(x))) {
                        msgTick = 0;
                        compsToSend.add(Component.literal("[POOP]").withStyle(ChatFormatting.GREEN)
                                .append(Component.literal(" Player ").withStyle(ChatFormatting.GRAY))
                                .append(Component.literal(PooperListConfig.CONFIG.poopers.get(x)).withStyle(ChatFormatting.AQUA).withStyle(ChatFormatting.BOLD))
                                .append(Component.literal( " is a Pooper! With reason: ").withStyle(ChatFormatting.GRAY))
                                .append(Component.literal(PooperListConfig.CONFIG.reasons.get(x)).withStyle(ChatFormatting.WHITE))
                                .append(Component.literal("!").withStyle(ChatFormatting.GRAY)));
                    }
                }
            }

            return true;

        });


        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (msgTick >= 0) {
                msgTick++;
            }
            if (msgTick == 2) {
                Minecraft.getInstance().player.sendSystemMessage(compsToSend.get(0));
                compsToSend.remove(0);
                if (compsToSend.isEmpty()) {
                    msgTick = -1;
                }
                else {
                    msgTick = 0;
                }
            }


            if (kickTick >= 0) {
                kickTick++;
            }

            if (kickTick == 10) {
                if (!PooperListConfig.CONFIG.kickMessage.isEmpty() && PooperListConfig.CONFIG.autoKick) {
                    Minecraft.getInstance().getConnection().sendCommand("pc " + PooperListConfig.CONFIG.kickMessage);
                }
            }

            if (kickTick == 20) {
                if (PooperListConfig.CONFIG.autoKick) {
                    Minecraft.getInstance().getConnection().sendCommand("p kick " + kixToKick.get(0));

                }
                kixToKick.remove(0);

                if (kixToKick.isEmpty()) {
                    msgTick = -1;
                }
                else {
                    msgTick = 0;
                }
            }




        });

    }




}
