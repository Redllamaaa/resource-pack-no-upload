package com.robsutar.rnu;

import com.robsutar.rnu.fabric.FabricListener;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ResourcePackNoUpload implements IResourcePackNoUploadInternal {
    private final MinecraftServer server;
    private final Logger logger;

    private final Impl impl = new Impl(this);
    private final FabricListener listener = new FabricListener(this);

    public ResourcePackNoUpload(MinecraftServer server, Logger logger) {
        this.server = server;
        this.logger = logger;
    }

    public void onEnable() {
        impl.onEnable();
    }

    public void onDisable() {
        impl.onDisable();
    }

    @Override
    public void onInitialConfigLoaded() {
        listener.register();
    }

    @Override
    public void onPackLoaded(ResourcePackInfo resourcePackInfo) {
        listener.onRNUPackLoaded(resourcePackInfo);
    }

    @Override
    public void saveResource(@NotNull String resourcePath, boolean replace) {
        if (resourcePath.isEmpty()) {
            throw new IllegalArgumentException("ResourcePath cannot be null or empty");
        }

        File dataFolder = getDataFolder();

        resourcePath = resourcePath.replace('\\', '/');
        InputStream in = getResource(resourcePath);
        if (in == null) {
            throw new IllegalArgumentException("The embedded resource '" + resourcePath + "' cannot be found in " + getId());
        }

        File outFile = new File(dataFolder, resourcePath);
        int lastIndex = resourcePath.lastIndexOf('/');
        File outDir = new File(dataFolder, resourcePath.substring(0, Math.max(lastIndex, 0)));

        if (!outDir.exists() && !outDir.mkdirs()) throw new IllegalStateException();

        if (outFile.exists() && !replace) {
            logger.log(Level.WARNING, "Could not save " + outFile.getName() + " to " + outFile + " because " + outFile.getName() + " already exists.");
            return;
        }
        try (InputStream src = in) {
            Files.copy(src, outFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            logger.log(Level.SEVERE, "Could not save " + outFile.getName() + " to " + outFile, ex);
        }
    }

    @Nullable
    public InputStream getResource(@NotNull String filename) {
        return getClass().getClassLoader().getResourceAsStream(filename);
    }

    public String getId() {
        return "resourcepacknoupload";
    }

    public String getName() {
        return "ResourcePackNoUpload";
    }

    @Override
    public File getDataFolder() {
        return FabricLoader.getInstance().getConfigDir().resolve(getId()).toFile();
    }

    @Override
    public Logger getLogger() {
        return logger;
    }

    public MinecraftServer getServer() {
        return server;
    }

    public Component text(String legacy) {
        return Component.nullToEmpty(legacy);
    }

    public FabricListener listener() {
        return listener;
    }

    @Override
    public @Nullable String getServerIp() {
        return server.getLocalIp();
    }

    @Override
    public Impl impl() {
        return impl;
    }
}