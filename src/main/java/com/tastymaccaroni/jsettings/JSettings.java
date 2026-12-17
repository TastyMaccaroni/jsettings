package com.tastymaccaroni.jsettings;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod("jsettings")
public final class JSettings {
	public JSettings() {
		if (FMLEnvironment.dist.isClient()) ClientSide.register();
	}
}
