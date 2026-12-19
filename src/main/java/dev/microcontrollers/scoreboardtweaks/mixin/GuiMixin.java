package dev.microcontrollers.scoreboardtweaks.mixin;

import dev.microcontrollers.scoreboardtweaks.config.ScoreboardTweaksConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Score;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Mixin(Gui.class)
public abstract class GuiMixin {
    @Inject(method = "displayScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void renderSidebar(GuiGraphics graphics, Objective objective, CallbackInfo ci) {
        ScoreboardTweaksConfig config = ScoreboardTweaksConfig.CONFIG.instance();
        Minecraft client = Minecraft.getInstance();
        if (config.removeScoreboard || (config.removeScoreboardInDebugHud && client.options.renderDebug)) {
            ci.cancel();
            return;
        }
        var board = objective.getScoreboard();
        List<Score> scores = new ArrayList<>(board.getPlayerScores(objective));
        scores.removeIf(s -> s.getOwner() == null || s.getOwner().startsWith("#"));
        scores.sort(Comparator.comparingInt(Score::getScore).reversed().thenComparing(Score::getOwner, String.CASE_INSENSITIVE_ORDER));
        int limit = Math.min(scores.size(), Math.max(1, config.maxLines));
        scores = scores.subList(0, limit);
        boolean sequential = scores.size() > 1;
        for (int i = 1; i < scores.size(); i++) {
            if (scores.get(i-1).getScore() - scores.get(i).getScore() != 1) sequential = false;
        }
        boolean hideNumbers = config.removeScore || (config.removeOnlySequentialScore && sequential);
        var font = client.font;
        Component title = objective.getDisplayName();
        List<Component> names = new ArrayList<>();
        int width = font.width(title);
        for (Score score : scores) {
            String owner = score.getOwner();
            Component name = PlayerTeam.formatNameForTeam(board.getPlayersTeam(owner), Component.literal(owner));
            names.add(name);
            width = Math.max(width, font.width(name) + (hideNumbers ? 0 : 2 + font.width(": " + score.getScore())));
        }
        float scale = Math.max(0.1f, config.scale);
        int screenWidth = (int)(client.getWindow().getGuiScaledWidth() / scale);
        int screenHeight = (int)(client.getWindow().getGuiScaledHeight() / scale);
        int right = screenWidth - 3 - config.moveHorizontally;
        int left = right - width - 2;
        int top = screenHeight / 2 + (limit * 9) / 3 - limit * 9 - 9 + config.moveVertically;
        graphics.pose().pushPose();
        graphics.pose().scale(scale, scale, 1);
        try {
            graphics.fill(left, top, right, top + 10, config.headerColor.getRGB());
            graphics.drawString(font, title, left + (right-left-font.width(title))/2, top + 1, 0xFFFFFFFF, config.headerShadow);
            for (int i = 0; i < limit; i++) {
                int y = top + 10 + i * 9;
                graphics.fill(left, y, right, y + 9, config.bodyColor.getRGB());
                graphics.drawString(font, names.get(i), left + 1, y, 0xFFFFFFFF, config.bodyShadow);
                if (!hideNumbers) {
                    String value = Integer.toString(scores.get(i).getScore());
                    graphics.drawString(font, value, right - 1 - font.width(value), y, config.scoreColor.getRGB(), config.numberShadow);
                }
            }
        } finally { graphics.pose().popPose(); }
        ci.cancel();
    }
}
