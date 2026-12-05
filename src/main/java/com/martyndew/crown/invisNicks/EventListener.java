package com.martyndew.crown.invisNicks;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.format.TextDecorationAndState;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.potion.PotionEffectType;

public class EventListener implements Listener {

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


}