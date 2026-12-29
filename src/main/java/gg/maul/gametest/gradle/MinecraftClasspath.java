package gg.maul.gametest.gradle;

import groovy.json.JsonSlurper;
import java.util.List;
import java.util.Map;
import org.gradle.api.Project;
import org.gradle.api.artifacts.DependencySet;
import org.gradle.api.artifacts.repositories.IvyArtifactRepository;
import org.gradle.api.file.FileCollection;

public final class MinecraftClasspath {
    private static final String VERSION_URL =
            "https://piston-meta.mojang.com/v1/packages/9e644161ef390571bf01f72f722d6a428aedbbfd/26.4.1.json";

    private MinecraftClasspath() {}

    public static FileCollection init(Project project) {
        var repositories = project.getBuildscript().getRepositories();
        repositories.maven(libraries -> libraries.setUrl("https://libraries.minecraft.net"));
        repositories.ivy(client -> {
            client.setUrl("https://piston-data.mojang.com/v1/objects");
            client.patternLayout(layout -> layout.artifact("[revision]/[module].jar"));
            client.metadataSources(IvyArtifactRepository.MetadataSources::artifact);
        });

        var minecraft = project.getBuildscript().getConfigurations().detachedConfiguration();
        minecraft.setTransitive(false);
        return minecraft.withDependencies(dependencies -> addMinecraft(project, dependencies));
    }

    @SuppressWarnings("unchecked")
    private static void addMinecraft(Project project, DependencySet dependencies) {
        var json = project.getResources().getText().fromUri(VERSION_URL).asString();
        var version = (Map<String, Object>) new JsonSlurper().parseText(json);
        var libraries = (List<Map<String, String>>) version.get("libraries");
        var downloads = (Map<String, Map<String, String>>) version.get("downloads");

        libraries.forEach(library -> dependencies.add(project.getDependencies().create(library.get("name"))));
        var client = "com.mojang:client:" + downloads.get("client").get("sha1");
        dependencies.add(project.getDependencies().create(client));
    }
}
