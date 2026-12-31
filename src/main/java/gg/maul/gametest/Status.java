package gg.maul.gametest;

import java.io.Serializable;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.world.entity.player.Player;

public record Status(
        float health,
        float maxHealth,
        float absorption,
        int armor,
        int food,
        int air,
        int level,
        float levelProgress,
        Map<String, Integer> effects) implements Serializable {

    static Status of(Player player) {
        var effects = new TreeMap<String, Integer>();
        for (var effect : player.getActiveEffects()) {
            effects.put(effect.getEffect().getRegisteredName(), effect.getAmplifier() + 1);
        }

        return new Status(
                player.getHealth(),
                player.getMaxHealth(),
                player.getAbsorptionAmount(),
                player.getArmorValue(),
                player.getFoodData().getFoodLevel(),
                player.getAirSupply(),
                player.experienceLevel,
                player.experienceProgress,
                effects);
    }
}
