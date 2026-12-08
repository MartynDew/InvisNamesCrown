package com.martyndew.crown.invisNicks;

import com.destroystokyo.paper.event.brigadier.AsyncPlayerSendCommandsEvent;
import com.destroystokyo.paper.event.server.AsyncTabCompleteEvent;
import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.format.TextDecorationAndState;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.server.ServerListPingEvent;
import org.bukkit.event.server.TabCompleteEvent;
import org.bukkit.potion.PotionEffectType;

import java.util.Iterator;
import java.util.List;

public class EventListener implements Listener {
    private final InvisNicks plugin;

    public EventListener(InvisNicks plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void OnChat(AsyncChatEvent event) {
        if (event.getPlayer().hasPotionEffect(PotionEffectType.INVISIBILITY)) {
            Server server = event.getPlayer().getServer();
            Component comp = Component.empty()
                    .append(Component.text("<"))
                    .append(Component.text("???").decorate(TextDecoration.OBFUSCATED))
                    .append(Component.text("> "))
                    .append(event.message());
            server.broadcast(comp); // отправка не от лица игрока а не то ай яй яй чат хедс видит
            event.setCancelled(true);

        }
    }
    @EventHandler
    public void OnDeath(PlayerDeathEvent event) {
        Player victim = event.getPlayer();
        if (victim.getKiller() == null) { return; }
        if (victim.hasPotionEffect(PotionEffectType.INVISIBILITY) || victim.getKiller().hasPotionEffect(PotionEffectType.INVISIBILITY)) {
            /// если просто убрать ник с сообщения
            // Component victimName = victim.hasPotionEffect(PotionEffectType.INVISIBILITY) ? Component.text("???").decorate(TextDecoration.OBFUSCATED) : Component.text(victim.getName());
            // Component killerName = victim.getKiller().hasPotionEffect(PotionEffectType.INVISIBILITY) ? Component.text("???").decorate(TextDecoration.OBFUSCATED) : Component.text(victim.getKiller().getName());
            // event.deathScreenMessageOverride(Component.translatable("death.attack.genericKill.player", victimName, killerName));
            // event.deathMessage(Component.translatable("death.attack.genericKill.player", victimName, killerName));
            /// убрать в комменты если нужен 1 вариант
            event.setShowDeathMessages(false);
        }
    }

    @EventHandler
    public void onPotion(EntityPotionEffectEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (event.getModifiedType() != PotionEffectType.INVISIBILITY) return;

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (player.hasPotionEffect(PotionEffectType.INVISIBILITY) || player.getScoreboardTags().contains("InvisNicksVanish")) {
                InvisNicks.hideFromTab(player);
            } else {
                InvisNicks.showInTab(player);
            }
            player.setPlayerProfile(player.getPlayerProfile());
        });
    }

    /// Заменить бы ??? на рандомные символы юникода ноо ладно

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player joined = event.getPlayer();
        if (!joined.hasPermission("invisnicks.bypass")) {
            for (Player target : Bukkit.getOnlinePlayers()) {
                if (target.hasPotionEffect(PotionEffectType.INVISIBILITY) || target.getScoreboardTags().contains("InvisNicksVanish")) { joined.unlistPlayer(target); }
        
        if (joined.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
            event.joinMessage(Component.translatable("multiplayer.player.joined", Component.text("???").decorate(TextDecoration.OBFUSCATED)).color(NamedTextColor.YELLOW));
            InvisNicks.hideFromTab(joined);
        }
        if (joined.getScoreboardTags().contains("InvisNicksVanish")) {
            InvisNicks.hideFromTab(joined);
        }
    }


    @EventHandler
    public void onLeave(PlayerQuitEvent event) {
        Player joined = event.getPlayer();
        if (joined.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
            event.quitMessage(Component.translatable("multiplayer.player.left", Component.text("???").decorate(TextDecoration.OBFUSCATED)).color(NamedTextColor.YELLOW));
        }
    }


    @EventHandler
    public void onPing(PaperServerListPingEvent event) {
        Iterator<PaperServerListPingEvent.ListedPlayerInfo> list = event.getListedPlayers().iterator();
        while (list.hasNext()) {
            Player player = Bukkit.getPlayer(list.next().id());
            if (player != null && player.hasPotionEffect(PotionEffectType.INVISIBILITY)) { list.remove(); }
        }
    }


    ///  Тут должен был быть метод чтобы убирать из автодопа но его НЕТ блять ОН НЕ РАБОТАЕТ СУКА Я РОТ ЕБАЛ.
    /// UPD: InvisNicks.list() InvisNicks.unlist() InvisNicks.showInTab() InvisNicks.hideInTab()
    /// UPD2: нет не юзать их. ^

}
