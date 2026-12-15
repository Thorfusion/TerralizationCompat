package com.thorfusion.terralizationcompat.client;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.client.ClientCommandHandler;

public final class RenderScaleCommand extends CommandBase {
    public static void install() {
        RenderScale.initialize(Minecraft.getMinecraft().mcDataDir.toPath());
        ClientCommandHandler.instance.registerCommand(new RenderScaleCommand());
    }

    @Override public String getCommandName() { return "renderscale"; }
    @Override public String getCommandUsage(ICommandSender sender) { return "/renderscale [25%-100% | 1/2 | 1/4]"; }
    @Override public int getRequiredPermissionLevel() { return 0; }

    @Override public List<?> addTabCompletionOptions(ICommandSender sender, String[] args) {
        return args.length == 1 ? getListOfStringsMatchingLastWord(args, "25%", "50%", "75%", "100%") : null;
    }

    @Override public void processCommand(ICommandSender sender, String[] args) {
        try {
            if (args.length > 1) throw new IllegalArgumentException();
            if (args.length == 1 && !RenderScale.save(args[0])) {
                sender.addChatMessage(new ChatComponentText("Could not save renderScale in terralizationcompat.json."));
                return;
            }
        } catch (IllegalArgumentException e) {
            sender.addChatMessage(new ChatComponentText(getCommandUsage(sender)));
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        String reason = WorldRendererScale.unavailable();
        String display = reason == null
            ? RenderScale.pixels(mc.displayWidth) + "x" + RenderScale.pixels(mc.displayHeight)
            : "native resolution (" + reason + ")";
        sender.addChatMessage(new ChatComponentText("World render scale " + RenderScale.percent() + "%  " + display));
    }
}
