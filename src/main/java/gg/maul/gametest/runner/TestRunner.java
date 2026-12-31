package gg.maul.gametest.runner;

import java.lang.reflect.InvocationTargetException;
import java.nio.file.Path;

public final class TestRunner {
    private static Path directory;

    static void main(String[] names) {
        var passed = true;
        for (var name : names) passed &= tryPlay(name);
        System.exit(passed ? 0 : 1);
    }

    static Path directory() {
        return directory;
    }

    private static boolean tryPlay(String name) {
        directory = Path.of(System.getenv("GAMETEST_OUTPUT_DIRECTORY"), name);
        var start = System.nanoTime();

        try {
            play(name);
            System.out.println("PASS " + name + ' ' + secondsSince(start));
            return true;
        } catch (Throwable e) {
            System.out.println("FAIL " + name + ' ' + secondsSince(start));
            printFailure(name, e);
            Clients.saveFailures();
            System.out.println("See " + directory);
            return false;
        } finally {
            Clients.closeAll();
        }
    }

    private static void play(String name) throws Throwable {
        var test = Class.forName(name).getDeclaredConstructor();
        test.setAccessible(true);
        var main = test.getDeclaringClass().getDeclaredMethod("main");
        main.setAccessible(true);

        try {
            main.invoke(test.newInstance());
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }

    private static void printFailure(String name, Throwable failure) {
        System.out.println(failure);
        for (var frame : failure.getStackTrace()) {
            System.out.println("    at " + frame);
            if (frame.getClassName().equals(name) && frame.getMethodName().equals("main")) break;
        }
    }

    private static String secondsSince(long start) {
        return (System.nanoTime() - start) / 100_000_000 / 10.0 + "s";
    }
}
