package gg.maul.gametest.game;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;

public final class Screenshots {
    private Screenshots() {}

    public static void save(Minecraft game, File file) {
        file.getParentFile().mkdirs();
        file.delete();

        Screenshot.takeScreenshot(game.gameRenderer.mainRenderTarget(), image -> {
            try (image) {
                var unfinished = new File(file.getPath() + ".tmp");
                image.writeToFile(unfinished);
                Files.move(unfinished.toPath(), file.toPath());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }
}
