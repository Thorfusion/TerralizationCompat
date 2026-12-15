package com.thorfusion.terralizationcompat.client;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import static com.thorfusion.terralizationcompat.client.ClientSettings.LOG;

public final class ServerEntries {
    private ServerEntries() {}

    public static void install() {
        Path game = Minecraft.getMinecraft().mcDataDir.toPath();
        try {
            int added = append(game.resolve("servers.dat"), ClientSettings.load(game).servers);
            if (added > 0) LOG.info("Added {} missing multiplayer entries", added);
        } catch (IOException | RuntimeException e) {
            LOG.warn("Could not add multiplayer entries. Keeping existing servers.dat", e);
        }
    }

    // Never do DNS lookups during startup. Treat the default port as optional.
    static String key(String address) {
        if (address == null) return "";
        String value = address.trim().toLowerCase(Locale.ROOT);
        if (value.isEmpty() || value.matches(".*[\\s/\\\\].*")) return "";
        int colon = value.lastIndexOf(':');
        if (colon >= 0 && (colon == value.indexOf(':') || (colon > 0 && value.charAt(colon - 1) == ']'))) {
            String port = value.substring(colon + 1);
            if (colon == 0 || !port.matches("[0-9]{1,5}")) return "";
            int number = Integer.parseInt(port);
            if (number < 1 || number > 65535) return "";
            if (number == 25565) value = value.substring(0, colon);
        }
        return value;
    }

    static int append(Path file, ClientSettings.Servers settings) throws IOException {
        if (settings == null || !settings.enabled || settings.entries == null || settings.entries.length == 0) return 0;

        // ServerList.loadServerList silently maps read failures to an empty list.
        // Work on the original NBT so a read failure cannot erase a player's list.
        NBTTagCompound root;
        if (Files.notExists(file)) {
            root = new NBTTagCompound();
            root.setTag("servers", new NBTTagList());
        } else {
            root = CompressedStreamTools.read(file.toFile());
        }
        if (root == null || !root.hasKey("servers", 9)) throw new IOException("Invalid server list");
        NBTTagList list = (NBTTagList) root.getTag("servers");
        if (list.func_150303_d() != 0 && list.func_150303_d() != 10) throw new IOException("Invalid server entries");
        Set<String> addresses = new HashSet<>();
        for (int i = 0; i < list.tagCount(); i++) {
            addresses.add(key(list.getCompoundTagAt(i).getString("ip")));
        }
        int added = 0;
        for (ClientSettings.Entry entry : settings.entries) {
            if (entry == null || entry.name == null || entry.name.trim().isEmpty()) continue;
            String address = key(entry.address);
            if (address.isEmpty() || !addresses.add(address)) continue;
            NBTTagCompound server = new NBTTagCompound();
            server.setString("name", entry.name.trim());
            server.setString("ip", entry.address.trim());
            list.appendTag(server);
            added++;
        }
        if (added == 0) return 0;

        Path temp = Files.createTempFile(file.toAbsolutePath().getParent(), "servers.", ".tmp");
        try {
            CompressedStreamTools.write(root, temp.toFile());
            try {
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
        return added;
    }
}
