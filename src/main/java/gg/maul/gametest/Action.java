package gg.maul.gametest;

import java.io.Serializable;
import java.util.function.Function;
import net.minecraft.client.Minecraft;

interface Action<T> extends Function<Minecraft, T>, Serializable {}
