package com.tudysmp.tudysettings.listener;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.event.PacketListenerAbstract;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.particle.Particle;
import com.github.retrooper.packetevents.protocol.particle.data.ParticleBlockStateData;
import com.github.retrooper.packetevents.protocol.particle.type.ParticleType;
import com.github.retrooper.packetevents.protocol.particle.type.ParticleTypes;
import com.github.retrooper.packetevents.protocol.sound.Sound;
import com.github.retrooper.packetevents.protocol.sound.Sounds;
import com.github.retrooper.packetevents.protocol.util.WeightedList;
import com.github.retrooper.packetevents.protocol.world.states.WrappedBlockState;
import com.github.retrooper.packetevents.protocol.world.states.type.StateTypes;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntitySoundEffect;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityStatus;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerExplosion;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerParticle;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSoundEffect;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerTeams;
import com.tudysmp.tudysettings.storage.PlayerSettingsManager;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SettingsPacketListener extends PacketListenerAbstract {

    private static final Particle<?> INVISIBLE_PARTICLE =
            new Particle<>(ParticleTypes.BLOCK, new ParticleBlockStateData(WrappedBlockState.getDefaultState(StateTypes.AIR)));

    private final PlayerSettingsManager settingsManager;
    // teamName -> last known original ScoreBoardTeamInfo (with rank prefix intact)
    private final Map<String, WrapperPlayServerTeams.ScoreBoardTeamInfo> teamInfoCache = new ConcurrentHashMap<>();

    public SettingsPacketListener(PlayerSettingsManager settingsManager) {
        super(PacketListenerPriority.NORMAL);
        this.settingsManager = settingsManager;
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        if (event.isCancelled()) {
            return;
        }
        Object playerObj = event.getPlayer();
        if (!(playerObj instanceof Player player)) {
            return;
        }
        UUID uuid = player.getUniqueId();
        PlayerSettingsManager.PlayerSettings s = settingsManager.getSettings(uuid);

        if (event.getPacketType() == PacketType.Play.Server.PARTICLE) {
            if (!s.totemParticles() || !s.explosionParticles()) {
                WrapperPlayServerParticle wrapper = new WrapperPlayServerParticle(event);
                Particle<?> particle = wrapper.getParticle();
                if (particle != null) {
                    ParticleType<?> type = particle.getType();
                    if (!s.totemParticles() && type == ParticleTypes.TOTEM_OF_UNDYING) {
                        event.setCancelled(true);
                        return;
                    }
                    if (!s.explosionParticles() && (type == ParticleTypes.EXPLOSION || type == ParticleTypes.EXPLOSION_EMITTER)) {
                        event.setCancelled(true);
                        return;
                    }
                }
            }
        } else if (event.getPacketType() == PacketType.Play.Server.ENTITY_STATUS) {
            WrapperPlayServerEntityStatus wrapper = new WrapperPlayServerEntityStatus(event);
            int status = wrapper.getStatus();
            // Status 35 = Totem of Undying pop particles (suppress for other entities when totemParticles is off)
            if (status == 35 && !s.totemParticles() && wrapper.getEntityId() != player.getEntityId()) {
                event.setCancelled(true);
            } else if (status == 23 && s.hideCoords() && wrapper.getEntityId() == player.getEntityId()) {
                // Keep reduced debug info active if hideCoords is ON
                wrapper.setStatus(22);
                event.markForReEncode(true);
            }
        } else if (event.getPacketType() == PacketType.Play.Server.EXPLOSION) {
            if (!s.explosionParticles() || !s.explosionSounds()) {
                WrapperPlayServerExplosion wrapper = new WrapperPlayServerExplosion(event);
                boolean modified = false;
                if (!s.explosionParticles()) {
                    wrapper.setParticle(INVISIBLE_PARTICLE);
                    wrapper.setSmallExplosionParticles(INVISIBLE_PARTICLE);
                    wrapper.setLargeExplosionParticles(INVISIBLE_PARTICLE);
                    wrapper.setBlockParticles(new WeightedList<>());
                    modified = true;
                }
                if (!s.explosionSounds()) {
                    wrapper.setPlaySound(false);
                    wrapper.setExplosionSound(Sounds.INTENTIONALLY_EMPTY);
                    modified = true;
                }
                if (modified) {
                    event.markForReEncode(true);
                }
            }
        } else if (event.getPacketType() == PacketType.Play.Server.SOUND_EFFECT) {
            if (!s.explosionSounds() || !s.serverSounds()) {
                WrapperPlayServerSoundEffect wrapper = new WrapperPlayServerSoundEffect(event);
                if (shouldSuppressSound(wrapper.getSound(), s)) {
                    event.setCancelled(true);
                }
            }
        } else if (event.getPacketType() == PacketType.Play.Server.ENTITY_SOUND_EFFECT) {
            if (!s.explosionSounds() || !s.serverSounds()) {
                WrapperPlayServerEntitySoundEffect wrapper = new WrapperPlayServerEntitySoundEffect(event);
                if (shouldSuppressSound(wrapper.getSound(), s)) {
                    event.setCancelled(true);
                }
            }
        } else if (event.getPacketType() == PacketType.Play.Server.TEAMS) {
            WrapperPlayServerTeams wrapper = new WrapperPlayServerTeams(event);
            WrapperPlayServerTeams.TeamMode mode = wrapper.getTeamMode();
            String teamName = wrapper.getTeamName();
            if (mode == WrapperPlayServerTeams.TeamMode.REMOVE) {
                teamInfoCache.remove(teamName);
                return;
            }
            Optional<WrapperPlayServerTeams.ScoreBoardTeamInfo> optInfo = wrapper.getTeamInfo();
            if (optInfo.isPresent()) {
                WrapperPlayServerTeams.ScoreBoardTeamInfo info = optInfo.get();
                // Cache original non-empty team info when viewer has ranks enabled
                if (s.showRanks()) {
                    teamInfoCache.put(teamName, copyTeamInfo(info, info.getPrefix()));
                } else {
                    teamInfoCache.putIfAbsent(teamName, copyTeamInfo(info, info.getPrefix()));
                    info.setPrefix(Component.empty());
                    wrapper.setTeamInfo(info);
                    event.markForReEncode(true);
                }
            }
        }
    }

    public void applyReducedDebugInfo(Player player, boolean hideCoords) {
        try {
            WrapperPlayServerEntityStatus packet = new WrapperPlayServerEntityStatus(
                    player.getEntityId(),
                    hideCoords ? 22 : 23
            );
            PacketEvents.getAPI().getPlayerManager().sendPacket(player, packet);
        } catch (Throwable ignored) {
        }
    }

    public void refreshRanksFor(Player player, boolean showRanks) {
        for (Map.Entry<String, WrapperPlayServerTeams.ScoreBoardTeamInfo> entry : teamInfoCache.entrySet()) {
            try {
                WrapperPlayServerTeams.ScoreBoardTeamInfo cached = entry.getValue();
                Component prefix = showRanks ? cached.getPrefix() : Component.empty();
                WrapperPlayServerTeams.ScoreBoardTeamInfo updated = copyTeamInfo(cached, prefix);
                WrapperPlayServerTeams packet = new WrapperPlayServerTeams(
                        entry.getKey(),
                        WrapperPlayServerTeams.TeamMode.UPDATE,
                        updated
                );
                PacketEvents.getAPI().getPlayerManager().sendPacket(player, packet);
            } catch (Throwable ignored) {
            }
        }
    }

    private WrapperPlayServerTeams.ScoreBoardTeamInfo copyTeamInfo(
            WrapperPlayServerTeams.ScoreBoardTeamInfo src,
            Component prefix
    ) {
        return new WrapperPlayServerTeams.ScoreBoardTeamInfo(
                src.getDisplayName(),
                prefix != null ? prefix : Component.empty(),
                src.getSuffix() != null ? src.getSuffix() : Component.empty(),
                src.getTagVisibility(),
                src.getCollisionRule(),
                src.getColor(),
                src.getOptionData()
        );
    }

    private boolean shouldSuppressSound(Sound sound, PlayerSettingsManager.PlayerSettings s) {
        if (sound == null || sound.getSoundId() == null) {
            return false;
        }
        String key = sound.getSoundId().getKey().toLowerCase(Locale.ROOT);
        if (!s.explosionSounds() && (key.contains("explode") || key.contains("explosion") || key.contains("wind_burst") || key.contains("respawn_anchor.deplete"))) {
            return true;
        }
        if (!s.serverSounds() && (key.startsWith("block.note_block.")
                || key.startsWith("ui.")
                || key.equals("entity.experience_orb.pickup")
                || key.equals("entity.player.levelup")
                || key.equals("entity.villager.no")
                || key.equals("entity.villager.yes"))) {
            return true;
        }
        return false;
    }
}
