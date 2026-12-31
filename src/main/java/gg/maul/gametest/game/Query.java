package gg.maul.gametest.game;

import java.io.Serializable;
import net.minecraft.client.Minecraft;

@FunctionalInterface
public interface Query<T> extends Serializable {
    T run(Minecraft game) throws Exception;
}
