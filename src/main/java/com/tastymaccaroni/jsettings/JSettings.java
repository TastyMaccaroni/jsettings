package com.tastymaccaroni.jsettings;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod("jsettings")
public final class JSettings {
	public JSettings() {
		if (FMLEnvironment.dist.isClient()) ClientSide.register();
	}
}
