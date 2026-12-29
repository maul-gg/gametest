package gg.maul.gametest.gradle;

import java.io.File;
import java.util.List;
import java.util.TreeMap;
import javax.inject.Inject;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.Classpath;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputFiles;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.Optional;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;
import org.gradle.api.tasks.options.Option;
import org.gradle.process.ExecOperations;
import org.gradle.work.DisableCachingByDefault;

@DisableCachingByDefault(because = "Plays on running servers")
public abstract class GameTest extends DefaultTask {
    @InputFiles
    @PathSensitive(PathSensitivity.RELATIVE)
    public abstract ConfigurableFileCollection getTests();

    @Classpath
    public abstract ConfigurableFileCollection getClasspath();

    @InputFiles
    @Optional
    @PathSensitive(PathSensitivity.RELATIVE)
    public abstract RegularFileProperty getResourcePack();

    @Input
    public abstract ListProperty<String> getOptions();

    @Internal
    public abstract DirectoryProperty getOutputDirectory();

    @Input
    @Optional
    @Option(option = "test", description = "Plays only the game test with this name.")
    public abstract Property<String> getTest();

    @Inject
    protected abstract ExecOperations getProcesses();

    public void option(String name, Object value) {
        getOptions().add(name + ":" + value);
    }

    @TaskAction
    void play() {
        var pack = getResourcePack().getAsFile().getOrNull();
        if (pack != null && !pack.exists()) throw new GradleException("There is no resource pack at " + pack);

        var packs = pack == null ? "\"vanilla\"" : "\"vanilla\",\"file/" + pack.getName() + '"';
        var options = "resourcePacks:[" + packs + "]\n" + String.join("\n", getOptions().get());

        var tests = new TreeMap<String, File>();
        getTests().forEach(file -> tests.put(file.getName().replace(".java", ""), file));
        var names = getTest().isPresent() ? List.of(getTest().get()) : tests.keySet();
        if (!tests.keySet().containsAll(names) || tests.isEmpty()) {
            throw new GradleException("There is no such game test, only " + tests.keySet());
        }

        for (var name : names) {
            getLogger().lifecycle("Playing {}", name);
            getProcesses().javaexec(game -> {
                game.getMainClass().set(tests.get(name).getPath());
                game.setClasspath(getClasspath());
                game.environment("GAMETEST_OPTIONS", options);
                game.environment("GAMETEST_RESOURCE_PACK_DIRECTORY", pack == null ? getTemporaryDir() : pack.getParent());
                game.environment("GAMETEST_OUTPUT_DIRECTORY", getOutputDirectory().get());
            });
        }
    }
}
