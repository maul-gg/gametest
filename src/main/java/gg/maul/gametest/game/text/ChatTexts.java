package gg.maul.gametest.game.text;

import gg.maul.gametest.game.Reflection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;

final class ChatTexts {
    private static final Set<GuiMessage> MATCHED = Collections.newSetFromMap(new IdentityHashMap<>());

    private ChatTexts() {}

    static List<String> find(Minecraft game) {
        return messages(game).stream().map(ChatTexts::text).toList();
    }

    static Optional<String> findNext(Minecraft game, String text) {
        var messages = messages(game);
        MATCHED.retainAll(messages);

        var match = messages.stream()
                .filter(message -> !MATCHED.contains(message) && text(message).contains(text))
                .findFirst();
        match.ifPresent(MATCHED::add);
        return match.map(ChatTexts::text);
    }

    private static List<GuiMessage> messages(Minecraft game) {
        List<GuiMessage> newestFirst =
                Reflection.read(ChatComponent.class, "allMessages", game.gui.hud.getChat());
        return newestFirst.reversed();
    }

    private static String text(GuiMessage message) {
        return TextCapture.toString(message.content().getVisualOrderText());
    }
}
