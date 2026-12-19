package dev.microcontrollers.scoreboardtweaks;

import dev.microcontrollers.scoreboardtweaks.config.ScoreboardTweaksConfig;
//? if fabric {
import net.fabricmc.api.ModInitializer;
//?}
//? if neoforge {
/*import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
*///?}

//? if neoforge
/*@Mod(value = "scoreboardtweaks", dist = Dist.CLIENT)*/
public class ScoreboardTweaks /*? if fabric {*/ implements ModInitializer /*?}*/ {
	//? if fabric {
	@Override
	public void onInitialize() {
		ScoreboardTweaksConfig.CONFIG.load();
	}
	//?}

	//? if neoforge {
    /*public ScoreboardTweaks() {
        ScoreboardTweaksConfig.CONFIG.load();
        ModLoadingContext.get().registerExtensionPoint(IConfigScreenFactory.class, () -> (client, parent) -> ScoreboardTweaksConfig.configScreen(parent));
    }
	*///?}
}