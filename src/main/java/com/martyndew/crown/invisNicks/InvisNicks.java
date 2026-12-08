package com.martyndew.crown.invisNicks;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.EventManager;
import com.github.retrooper.packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.protocol.player.GameMode;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfoRemove;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfoUpdate;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffectType;

import java.util.EnumSet;
import java.util.List;

public final class InvisNicks extends JavaPlugin {


    // апешк
    @Override
    public void onLoad() {
        PacketEvents.setAPI(SpigotPacketEventsBuilder.build(this));
        PacketEvents.getAPI().load();

        /*
         * MORE CODE MAY APPEAR HERE (such as registering listeners)
         */
    }

    @Override
    public void onEnable() {
        PacketEvents.getAPI().init();
        EventManager events = PacketEvents.getAPI().getEventManager();
        events.registerListener(new PacketsListener() {
        }, PacketListenerPriority.NORMAL);
        this.getServer().getPluginManager().registerEvents(new EventListener(this), this);
        // редирект листа
        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            final Commands commands = event.registrar();

            commands.register(
                    Commands.literal("list")
                            .executes(ctx -> {
                                listCommand(ctx.getSource().getSender());
                                return 1;
                            })
                            .build());

            commands.register(
                    Commands.literal("mimicry")
                            .requires(source -> source.getSender().hasPermission("invisnicks.mimicry"))
                            .executes(ctx -> {
                                mimicry(ctx.getSource().getSender(), null);
                                return 1;
                            })
                            .then(Commands.argument("text", StringArgumentType.word())
                                    .executes(ctx -> {
                                        String text = StringArgumentType.getString(ctx, "text");
                                        mimicry(ctx.getSource().getSender(), text);
                                        return 1;
                                    })
                            )
                            .build());

        });

    }

    @Override
    public void onDisable() {
        PacketEvents.getAPI().terminate();
        for (Player player : Bukkit.getOnlinePlayers()) {
            showInTab(player);
        }
    }

    /// ВСПОМОГАШКИ

    public static void hideFromTab(Player target) {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            if (!viewer.hasPermission("invisnicks.bypass")) {
                viewer.unlistPlayer(target);
            }
        }
    }

    public static void showInTab(Player target) {
        for (Player viewer : Bukkit.getOnlinePlayers()) {
            viewer.listPlayer(target);
        }
    }

    private void mimicry(CommandSender sender, String name) {
        if (!(sender instanceof Player player)) { return; }
        PlayerProfile profile = player.getPlayerProfile();
        if (name == null) {
            player.displayName(Component.text(player.getName()));
            player.removeScoreboardTag("InvisNicksVanish");
            player.setPlayerProfile(profile); // обновление профиля через пакет
            showInTab(player);
        }
        else {
            player.displayName(Component.text(name));
            player.addScoreboardTag("InvisNicksVanish");
            player.setPlayerProfile(player.getPlayerProfile()); // и тут
            hideFromTab(player);
        }

    }

    private void listCommand(CommandSender sender) {
        List<Player> playersToShow;

        if (sender.hasPermission("invisnicks.bypass")) {
            playersToShow = List.copyOf(Bukkit.getOnlinePlayers());
        } else {
            if (!(sender instanceof Player viewer)) { return; }
            playersToShow = Bukkit.getOnlinePlayers().stream()
                    .filter(target -> (viewer.canSee(target)) && !target.hasPotionEffect(PotionEffectType.INVISIBILITY))
                    .map(target -> (Player) target)
                    .toList();
        }

        List<TextComponent> playerComponents = playersToShow.stream()
                .map(p -> p.hasPotionEffect(PotionEffectType.INVISIBILITY)
                        ? Component.text(p.getName() + " [Инвиз]", NamedTextColor.GRAY)
                        : Component.text(p.getName(), NamedTextColor.WHITE))
                .toList();

        Component message = Component.translatable(
                "commands.list.players",
                Component.text(playersToShow.size()),
                Component.text(Bukkit.getMaxPlayers()),
                Component.join(JoinConfiguration.commas(true), playerComponents)
        );

        sender.sendMessage(message);
    }


    /// теперь нет методов как юзать ибо два этих метода удаляют игрока с клиентов. мб чет придумаю
//    public static void list(Player receiver, Player target) {
//        User targetUser = PacketEvents.getAPI().getPlayerManager().getUser(target);
//        if (targetUser == null) { return; }
//
//        // бля я больше не буду в 1 строку писать это же пизда
//        WrapperPlayServerPlayerInfoUpdate.PlayerInfo info = new WrapperPlayServerPlayerInfoUpdate.PlayerInfo(targetUser.getProfile(),  true,  target.getPing(),  GameMode.getById(target.getGameMode().getValue()),  null,  null);
//
//        WrapperPlayServerPlayerInfoUpdate packet = new WrapperPlayServerPlayerInfoUpdate(
//                EnumSet.of(
//                        WrapperPlayServerPlayerInfoUpdate.Action.ADD_PLAYER,
//                        WrapperPlayServerPlayerInfoUpdate.Action.UPDATE_GAME_MODE,
//                        WrapperPlayServerPlayerInfoUpdate.Action.UPDATE_LISTED,
//                        WrapperPlayServerPlayerInfoUpdate.Action.UPDATE_LATENCY
//                ),
//                List.of(info)
//        );
//
//        PacketEvents.getAPI().getPlayerManager().sendPacket(receiver, packet);
//        receiver.listPlayer(target);
//    }
//
//    public static void unlist(Player receiver, Player target) {
//        if (receiver.hasPermission("invisnicks.bypass")) { return; }
//        WrapperPlayServerPlayerInfoRemove packet =
//                new WrapperPlayServerPlayerInfoRemove(target.getUniqueId());
//        PacketEvents.getAPI().getPlayerManager().sendPacket(receiver, packet);
//        receiver.unlistPlayer(target);
//    }


}
