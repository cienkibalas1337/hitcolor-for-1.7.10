package pl.hitcolor;

import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;

public class HitColorCommand extends CommandBase {

    @Override public String getCommandName() { return "hitcolor"; }

    @Override public String getCommandUsage(ICommandSender s) {
        return "/hitcolor <on|off|reset|#RRGGBB|r g b> [krycie 0-100]";
    }

    @Override public int getRequiredPermissionLevel() { return 0; }

    @Override public boolean canCommandSenderUseCommand(ICommandSender s) { return true; }

    @Override
    public void processCommand(ICommandSender s, String[] args) {
        try {
            if (args.length == 0) { msg(s, getCommandUsage(s)); return; }

            String first = args[0];
            int alphaIdx;

            if (first.equalsIgnoreCase("on")) {
                HitColorMod.enabled = true; alphaIdx = -1;
            } else if (first.equalsIgnoreCase("off")) {
                HitColorMod.enabled = false; alphaIdx = -1;
            } else if (first.equalsIgnoreCase("reset")) {
                HitColorMod.enabled = true;
                HitColorMod.r = 255; HitColorMod.g = 0; HitColorMod.b = 0; HitColorMod.a = 40;
                alphaIdx = -1;
            } else if (first.startsWith("#") || (first.length() == 6 && first.matches("[0-9a-fA-F]{6}"))) {
                int v = Integer.parseInt(first.replace("#", ""), 16);
                HitColorMod.r = (v >> 16) & 255;
                HitColorMod.g = (v >> 8) & 255;
                HitColorMod.b = v & 255;
                HitColorMod.enabled = true;
                alphaIdx = 1;
            } else if (args.length >= 3) {
                HitColorMod.r = clamp(Integer.parseInt(args[0]), 255);
                HitColorMod.g = clamp(Integer.parseInt(args[1]), 255);
                HitColorMod.b = clamp(Integer.parseInt(args[2]), 255);
                HitColorMod.enabled = true;
                alphaIdx = 3;
            } else {
                msg(s, getCommandUsage(s)); return;
            }

            if (alphaIdx > 0 && args.length > alphaIdx) {
                HitColorMod.a = clamp(Integer.parseInt(args[alphaIdx]), 100);
            }

            HitColorMod.apply();
            msg(s, "HitColor: " + (HitColorMod.enabled ? "ON" : "OFF")
                    + " | RGB(" + HitColorMod.r + ", " + HitColorMod.g + ", " + HitColorMod.b
                    + ") | krycie " + HitColorMod.a + "%");
        } catch (NumberFormatException ex) {
            msg(s, "Zla liczba. " + getCommandUsage(s));
        }
    }

    private static int clamp(int v, int max) { return Math.max(0, Math.min(max, v)); }

    private static void msg(ICommandSender s, String t) { s.addChatMessage(new ChatComponentText(t)); }
}
