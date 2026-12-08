package com.martyndew.crown.invisNicks;

import com.github.retrooper.packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.player.UserProfile;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerInfoUpdate;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerUpdateHealth;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import org.jspecify.annotations.NullMarked;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@NullMarked
public class PacketsListener implements PacketListener {

    /// убирает игрока с мира к ХУЯМ, не знаю как это юзать, пока закоменнчу.
//    @Override
//    public void onPacketSend(PacketSendEvent event) {
//        if (event.getPacketType() != PacketType.Play.Server.PLAYER_INFO_UPDATE) { return; }
//
//        Player receiver = event.getPlayer();
//        if (receiver == null || receiver.hasPermission("invisnicks.bypass")) { return; }
//
//        WrapperPlayServerPlayerInfoUpdate packet = new WrapperPlayServerPlayerInfoUpdate(event);
//        List<WrapperPlayServerPlayerInfoUpdate.PlayerInfo> entries = new ArrayList<>(packet.getEntries());
//
//        boolean removed = entries.removeIf(info -> {
//            Player target = Bukkit.getPlayer(info.getProfileId());
//            return target != null && (target.hasPotionEffect(PotionEffectType.INVISIBILITY) || target.getScoreboardTags().contains("InvisNicksVanish"));
//        });
//
//        if (!removed) { return; }
//
//        if (entries.isEmpty()) {
//            event.setCancelled(true);
//        } else {
//            packet.setEntries(entries);
//            event.markForReEncode(true);
//        }
//    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        if (event.getPacketType() != PacketType.Play.Server.PLAYER_INFO_UPDATE) { return; }

        Player receiver = event.getPlayer();
        if (receiver == null || receiver.hasPermission("invisnicks.bypass")) { return; }

        WrapperPlayServerPlayerInfoUpdate packet = new WrapperPlayServerPlayerInfoUpdate(event);

        for (WrapperPlayServerPlayerInfoUpdate.PlayerInfo info : packet.getEntries()) {
            UserProfile profile = info.getGameProfile();
            if (profile == null) { continue; }

            Player target = Bukkit.getPlayer(profile.getUUID());
            if (target == null || target.equals(receiver)) { continue; }

            if (target.hasPotionEffect(PotionEffectType.INVISIBILITY)) {
                profile.setName("");
            } else if (target.getScoreboardTags().contains("InvisNicksVanish")) {
                String fakeName = PlainTextComponentSerializer.plainText().serialize(target.displayName());
                if (fakeName.length() > 16) { fakeName = fakeName.substring(0, 16); }
                profile.setName(fakeName);
            }
        }

        event.markForReEncode(true);
    }

}
