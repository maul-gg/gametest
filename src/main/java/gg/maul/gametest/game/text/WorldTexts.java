package gg.maul.gametest.game.text;

import gg.maul.gametest.game.Reflection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.state.SignRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.TextDisplayEntityRenderState;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.network.chat.Component;

final class WorldTexts {
    private WorldTexts() {}

    static List<String> find(Minecraft game) {
        var world = extractWorld(game);
        var entityTexts = world.entityRenderStates.stream().flatMap(WorldTexts::texts);
        var signTexts = world.blockEntityRenderStates.stream().flatMap(WorldTexts::texts);

        return Stream.concat(entityTexts, signTexts)
                .map(text -> TextCapture.toString(text.getVisualOrderText()))
                .filter(text -> !text.isBlank())
                .toList();
    }

    private static LevelRenderState extractWorld(Minecraft game) {
        var world = new LevelRenderState();
        var camera = game.gameRenderer.mainCamera();
        var time = game.getDeltaTracker();

        Reflection.call(LevelExtractor.class, "extractVisibleEntities", game.levelExtractor,
                camera, camera.getCullFrustum(), time, world);
        Reflection.call(LevelExtractor.class, "extractVisibleBlockEntities", game.levelExtractor,
                camera, time.getGameTimeDeltaPartialTick(false), world);
        return world;
    }

    private static Stream<Component> texts(EntityRenderState entity) {
        var floating = entity instanceof TextDisplayEntityRenderState display && display.textRenderState != null
                ? display.textRenderState.text()
                : null;
        return Stream.of(entity.nameTag, entity.scoreText, floating).filter(Objects::nonNull);
    }

    private static Stream<Component> texts(BlockEntityRenderState block) {
        if (!(block instanceof SignRenderState sign)) return Stream.empty();

        return Stream.of(sign.frontText, sign.backText)
                .filter(Objects::nonNull)
                .flatMap(side -> side.getMessages(sign.isTextFilteringEnabled).stream());
    }
}
