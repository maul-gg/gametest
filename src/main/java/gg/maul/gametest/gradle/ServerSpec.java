package gg.maul.gametest.gradle;

import org.gradle.api.provider.Property;

public interface ServerSpec {
    Property<String> getTask();

    Property<Integer> getPort();

    Property<String> getWaitFor();
}
