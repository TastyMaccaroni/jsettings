package com.tastymaccaroni.jsettings;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Runs before Minecraft reads options.txt, so the first launch already has the right settings. */
public final class PreLaunch implements PreLaunchEntrypoint {
	static final Logger LOG = LoggerFactory.getLogger("JSettings");
	static List<Applier.Setting> appliedNow = List.of();

	@Override
	public void onPreLaunch() {
		try (BufferedReader in = new BufferedReader(new InputStreamReader(
				PreLaunch.class.getResourceAsStream("/jsettings.txt"), StandardCharsets.UTF_8))) {
			FabricLoader loader = FabricLoader.getInstance();
			appliedNow = Applier.apply(loader.getGameDir(), Applier.parse(in.lines().toList()), loader::isModLoaded);
			LOG.info("[JSettings] applied {} settings", appliedNow.size());
		} catch (Exception e) {
			LOG.error("[JSettings] could not apply settings; the game will start with what it had", e);
		}
	}
}
