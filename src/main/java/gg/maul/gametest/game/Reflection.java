package gg.maul.gametest.game;

import java.util.Arrays;

public final class Reflection {
    private Reflection() {}

    @SuppressWarnings("unchecked")
    public static <T> T read(Class<?> type, String field, Object owner) {
        try {
            var member = type.getDeclaredField(field);
            member.setAccessible(true);
            return (T) member.get(owner);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void call(Class<?> type, String method, Object owner, Object... arguments) {
        try {
            var member = Arrays.stream(type.getDeclaredMethods())
                    .filter(candidate -> candidate.getName().equals(method))
                    .findFirst()
                    .orElseThrow(() -> new NoSuchMethodException(type + " has no " + method));
            member.setAccessible(true);
            member.invoke(owner, arguments);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
