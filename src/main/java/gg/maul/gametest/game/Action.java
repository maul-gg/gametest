package gg.maul.gametest.game;

import java.io.Serializable;
import net.minecraft.client.Minecraft;

@FunctionalInterface
public interface Action extends Serializable {
    void run(Minecraft game) throws Exception;
}
