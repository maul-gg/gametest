package gg.maul.gametest;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;

final class Screenshots {
    private Screenshots() {}

    static void save(Minecraft game, File file) {
        file.getParentFile().mkdirs();
        file.delete();

        Screenshot.takeScreenshot(game.gameRenderer.mainRenderTarget(), image -> {
            try (image) {
                image.writeToFile(file);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }
}
