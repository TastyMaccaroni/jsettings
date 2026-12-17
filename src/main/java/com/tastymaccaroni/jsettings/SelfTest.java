package com.tastymaccaroni.jsettings;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.client.tutorial.TutorialStep;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;

import java.nio.file.Files;
import java.util.Objects;

/** CI only (-Djsettings.selftest=true): reads the live options at the title screen and reports PASS/FAIL. */
final class SelfTest {
	private SelfTest() {}

	static final boolean ENABLED = Boolean.getBoolean("jsettings.selftest");
	private static int ticks, pass, fail;

	static void register() {
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.getOverlay() != null || client.currentScreen == null) return;
			if (++ticks == 60) run(client);
			if (ticks == 80) client.scheduleStop();
		});
	}

	private static void check(String name, Object expected, Object actual) {
		boolean ok = Objects.equals(expected, actual);
		if (ok) pass++; else fail++;
		PreLaunch.LOG.info("[JSettings SelfTest] {} {} = {}{}", ok ? "PASS" : "FAIL", name, actual, ok ? "" : " (wanted " + expected + ")");
	}

	private static void key(GameOptions o, String name, String expected) {
		String actual = "missing";
		for (KeyBinding k : o.allKeys) if (k.getTranslationKey().equals(name)) actual = k.getBoundKeyTranslationKey();
		check(name, expected, actual);
	}

	private static void volume(GameOptions o, SoundCategory c, int percent) {
		check("volume " + c.getName(), percent, Math.round(o.getSoundVolume(c) * 100));
	}

	/** Reads a switch from Essential's own live settings. */
	private static void essential(String name, boolean expected) {
		Object actual;
		try {
			Class<?> config = Class.forName("gg.essential.config.EssentialConfig");
			actual = config.getMethod("get" + name).invoke(config.getField("INSTANCE").get(null));
		} catch (ReflectiveOperationException e) {
			actual = e.toString();
		}
		check("essential " + name, expected, actual);
	}

	private static void run(MinecraftClient client) {
		GameOptions o = client.options;
		String none = "key.keyboard.unknown";
		check("first screen is the title, not narrator setup", true, client.currentScreen instanceof TitleScreen);
		check("narrator", 0, o.getNarrator().getValue().getId());
		check("narrator hotkey", false, o.getNarratorHotkey().getValue());
		check("tutorial", TutorialStep.NONE, o.tutorialStep);
		check("skip multiplayer warning", true, o.skipMultiplayerWarning);
		volume(o, SoundCategory.MASTER, 100);
		volume(o, SoundCategory.MUSIC, 0);
		volume(o, SoundCategory.RECORDS, 64);
		volume(o, SoundCategory.BLOCKS, 80);
		volume(o, SoundCategory.WEATHER, 30);
		volume(o, SoundCategory.HOSTILE, 80);
		volume(o, SoundCategory.NEUTRAL, 80);
		volume(o, SoundCategory.AMBIENT, 50);
		volume(o, SoundCategory.PLAYERS, 100);
		check("fov", 100, o.getFov().getValue());
		check("gui scale", 3, o.getGuiScale().getValue());
		check("gui scale on screen", 3.0, client.getWindow().getScaleFactor());
		check("vsync", false, o.getEnableVsync().getValue());
		check("max fps (260 = unlimited)", 260, o.getMaxFps().getValue());
		check("brightness", 1.0, o.getGamma().getValue());
		check("render distance", 24, o.getViewDistance().getValue());
		check("simulation distance", 24, o.getSimulationDistance().getValue());
		check("chat width px", 140, ChatHud.getWidth(o.getChatWidth().getValue()));
		key(o, "key.sneak", "key.keyboard.left.shift");
		key(o, "key.sprint", "key.keyboard.left.control");
		key(o, "key.saveToolbarActivator", none);
		key(o, "key.loadToolbarActivator", none);
		key(o, "keybind.name.EMOTE_WHEEL", "key.keyboard.r");
		key(o, "keybind.name.CHAT_PEEK", none);
		key(o, "keybind.name.ESSENTIAL_FRIENDS", none);
		key(o, "keybind.name.MENU_ACCESS", none);
		key(o, "keybind.name.COSMETIC_STUDIO", none);
		key(o, "iris.keybind.reload", none);
		key(o, "iris.keybind.toggleShaders", none);
		key(o, "iris.keybind.shaderPackSelection", none);
		key(o, "iris.keybind.wireframe", none);
		essential("DisableAllNotifications", true);
		essential("FriendConnectionStatus", false);
		essential("MessageReceivedNotifications", false);
		essential("GroupMessageReceivedNotifications", false);
		essential("MessageSound", false);
		essential("UpdateModal", false);
		check("fullscreen", true, o.getFullscreen().getValue());
		String cwb = "missing";
		try { cwb = Files.readString(FabricLoader.getInstance().getConfigDir().resolve("cwb.json")); } catch (Exception ignored) { }
		check("cubes without borders is borderless", true, cwb.contains("\"fullscreenMode\": \"BORDERLESS\""));

		SystemToast.Type unsecure = SystemToast.Type.UNSECURE_SERVER_WARNING;
		client.getToastManager().add(SystemToast.create(client, unsecure, Text.literal("test"), Text.literal("test")));
		client.getToastManager().add(SystemToast.create(client, SystemToast.Type.PERIODIC_NOTIFICATION, Text.literal("test"), Text.literal("test")));
		check("chat warning popup blocked", null, client.getToastManager().getToast(SystemToast.class, unsecure));
		check("other popups still work", true, client.getToastManager().getToast(SystemToast.class, SystemToast.Type.PERIODIC_NOTIFICATION) != null);

		ScreenshotRecorder.saveScreenshot(client.runDirectory, client.getFramebuffer(), t -> { });
		PreLaunch.LOG.info("[JSettings SelfTest] DONE pass={} fail={}", pass, fail);
	}
}
