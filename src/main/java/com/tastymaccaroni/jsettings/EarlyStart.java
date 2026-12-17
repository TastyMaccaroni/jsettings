package com.tastymaccaroni.jsettings;

import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.loading.LoadingModList;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

/** Forge has no "before launch" step for mods; a mixin plugin is the one thing it runs before Minecraft reads options.txt. */
public final class EarlyStart implements IMixinConfigPlugin {
	static final Logger LOG = LoggerFactory.getLogger("JSettings");
	static List<Applier.Setting> appliedNow = List.of();

	private static boolean installed(String modId) {
		return LoadingModList.get().getModFileById(modId) != null;
	}

	@Override
	public void onLoad(String mixinPackage) {
		if (!FMLLoader.getDist().isClient()) return;
		try (BufferedReader in = new BufferedReader(new InputStreamReader(
				EarlyStart.class.getResourceAsStream("/jsettings.txt"), StandardCharsets.UTF_8))) {
			appliedNow = Applier.apply(FMLPaths.GAMEDIR.get(), Applier.parse(in.lines().toList()), EarlyStart::installed);
			LOG.info("[JSettings] applied {} settings", appliedNow.size());
		} catch (Exception e) {
			LOG.error("[JSettings] could not apply settings; the game will start with what it had", e);
		}
	}

	@Override public String getRefMapperConfig() { return null; }
	@Override public boolean shouldApplyMixin(String target, String mixin) { return true; }
	@Override public void acceptTargets(Set<String> mine, Set<String> others) { }
	@Override public List<String> getMixins() { return null; }
	@Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) { }
	@Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) { }
}
