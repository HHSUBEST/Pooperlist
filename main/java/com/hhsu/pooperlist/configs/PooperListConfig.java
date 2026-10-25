package com.hhsu.pooperlist.configs;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class PooperListConfig {
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("pooperlist.json");
    public static Config CONFIG = new Config();

    public static void load()
    {
        if (Files.exists(CONFIG_PATH))
        {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH))
            {
                Gson gson = new Gson();
                CONFIG = gson.fromJson(reader, Config.class);
            } catch (IOException e)
            {
                e.printStackTrace();
            }

        }

    }

    public static void save()
    {
        try (Writer writer = Files.newBufferedWriter(CONFIG_PATH))
        {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(CONFIG, writer);
        } catch (IOException e)
        {
            e.printStackTrace();
        }
    }
}
