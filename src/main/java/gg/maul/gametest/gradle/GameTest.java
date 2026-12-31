package gg.maul.gametest.gradle;

import java.io.File;
import java.util.Set;
import java.util.TreeSet;
import javax.inject.Inject;
import org.gradle.api.DefaultTask;
import org.gradle.api.GradleException;
import org.gradle.api.file.ConfigurableFileCollection;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.FileSystemOperations;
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
    @Option(option = "test", description = "Plays only the game test with this name. Can be repeated.")
    public abstract ListProperty<String> getSelectedTests();

    @Internal
    @Option(option = "reuse-clients", description = "Keeps Minecraft running for the next run.")
    public abstract Property<Boolean> getReuseClients();

    @Internal
    public abstract DirectoryProperty getClientDirectory();

    @Inject
    protected abstract FileSystemOperations getFiles();

    @Inject
    protected abstract ExecOperations getProcesses();

    public void option(String name, Object value) {
        getOptions().add(name + ":" + value);
    }

    @TaskAction
    void play() {
        var resourcePack = getResourcePack().getAsFile().getOrNull();
        if (resourcePack != null && !resourcePack.exists()) {
            throw new GradleException("There is no resource pack at " + resourcePack);
        }

        var names = selectTests();
        getFiles().delete(old -> names.forEach(name -> old.delete(getOutputDirectory().dir(name))));

        var result = getProcesses().javaexec(runner -> {
            runner.getMainClass().set("gg.maul.gametest.runner.TestRunner");
            runner.args(names);
            runner.setIgnoreExitValue(true);
            runner.setClasspath(getClasspath());
            runner.environment("GAMETEST_OPTIONS", createOptions(resourcePack));
            runner.environment("GAMETEST_REUSE_CLIENTS", getReuseClients().get());
            runner.environment("GAMETEST_CLIENT_DIRECTORY", getClientDirectory().get());
            runner.environment("GAMETEST_OUTPUT_DIRECTORY", getOutputDirectory().get());
            if (resourcePack != null) runner.environment("GAMETEST_RESOURCE_PACK", resourcePack);
        });
        if (result.getExitValue() != 0) throw new GradleException("Not every game test passed");
    }

    private Set<String> selectTests() {
        var tests = new TreeSet<String>();
        getTests().forEach(file -> tests.add(file.getName().replace(".java", "")));
        if (tests.isEmpty()) throw new GradleException("There are no game tests in src/gametest/java");

        var selected = new TreeSet<>(getSelectedTests().get());
        if (selected.isEmpty()) return tests;

        if (!tests.containsAll(selected)) {
            selected.removeAll(tests);
            throw new GradleException(
                    "There is no game test named " + String.join(" or ", selected) + ", only " + tests);
        }
        return selected;
    }

    private String createOptions(File resourcePack) {
        var packs = resourcePack == null ? "\"vanilla\"" : "\"vanilla\",\"file/" + resourcePack.getName() + '"';
        return "resourcePacks:[" + packs + "]\n" + String.join("\n", getOptions().get());
    }
}
