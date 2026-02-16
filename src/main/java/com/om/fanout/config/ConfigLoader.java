package com.om.fanout.config;

import java.io.InputStream;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.constructor.Constructor;
import java.io.FileInputStream;
import java.io.IOException;

public class ConfigLoader {
    public AppConfig load() {
        try (InputStream inputStream = new FileInputStream("src/main/resources/application.yaml")) {
            LoaderOptions options = new LoaderOptions();
            Yaml yaml = new Yaml(new Constructor(AppConfig.class, options));
            return yaml.load(inputStream);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load configuration", e);
        }
    }
}
