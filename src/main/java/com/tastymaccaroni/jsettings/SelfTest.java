package com.tastymaccaroni.jsettings;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Files;
import java.util.Objects;

/** CI only (-Djsettings.selftest=true): reads the live options at the title screen and reports PASS/FAIL. */
final class SelfTest {
	private SelfTest() {}

	static final boolean ENABLED = Boolean.getBoolean("jsettings.selftest");
	private static int ticks, pass, fail;

	static void tick(Minecraft mc) {
		if (mc.screen == null) return;
		if (++ticks == 60) run(mc);
		if (ticks == 80) mc.stop();
	}

	private static void check(String name, Object expected, Object actual) {
		boolean ok = Objects.equals(expected, actual);
		if (ok) pass++; else fail++;
		EarlyStart.LOG.info("[JSettings SelfTest] {} {} = {}{}", ok ? "PASS" : "FAIL", name, actual, ok ? "" : " (wanted " + expected + ")");
	}

	private static void key(Options o, String name, String expected) {
		String actual = "missing";
		for (KeyMapping k : o.keyMappings) if (k.getName().equals(name)) actual = k.saveString();
		check(name, expected, actual);
	}

	private static void volume(Options o, SoundSource c, int percent) {
		check("volume " + c.getName(), percent, Math.round(o.getSoundSourceVolume(c) * 100));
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

	private static void run(Minecraft client) {
		Options o = client.options;
		String none = "key.keyboard.unknown";
		check("first screen is the title, not narrator setup", true, client.screen instanceof TitleScreen);
		check("narrator", 0, o.narrator().get().getId());
		check("narrator hotkey", false, o.narratorHotkey().get());
		check("tutorial", TutorialSteps.NONE, o.tutorialStep);
		check("skip multiplayer warning", true, o.skipMultiplayerWarning);
		volume(o, SoundSource.MASTER, 100);
		volume(o, SoundSource.MUSIC, 0);
		volume(o, SoundSource.RECORDS, 64);
		volume(o, SoundSource.BLOCKS, 80);
		volume(o, SoundSource.WEATHER, 30);
		volume(o, SoundSource.HOSTILE, 80);
		volume(o, SoundSource.NEUTRAL, 80);
		volume(o, SoundSource.AMBIENT, 50);
		volume(o, SoundSource.PLAYERS, 100);
		check("fov", 100, o.fov().get());
		check("gui scale", 3, o.guiScale().get());
		check("gui scale on screen", 3.0, client.getWindow().getGuiScale());
		check("vsync", false, o.enableVsync().get());
		check("max fps (260 = unlimited)", 260, o.framerateLimit().get());
		check("brightness", 1.0, o.gamma().get());
		check("render distance", 24, o.renderDistance().get());
		check("simulation distance", 24, o.simulationDistance().get());
		check("chat width px", 140, ChatComponent.getWidth(o.chatWidth().get()));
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
		check("fullscreen", true, o.fullscreen().get());
		String cwb = "missing";
		try { cwb = Files.readString(FMLPaths.CONFIGDIR.get().resolve("cwb.json")); } catch (Exception ignored) { }
		check("cubes without borders is borderless", true, cwb.contains("\"fullscreenMode\": \"BORDERLESS\""));

		SystemToast.SystemToastId unsecure = SystemToast.SystemToastId.UNSECURE_SERVER_WARNING;
		client.getToasts().addToast(SystemToast.multiline(client, unsecure, Component.literal("test"), Component.literal("test")));
		client.getToasts().addToast(SystemToast.multiline(client, SystemToast.SystemToastId.PERIODIC_NOTIFICATION, Component.literal("test"), Component.literal("test")));
		check("chat warning popup blocked", null, client.getToasts().getToast(SystemToast.class, unsecure));
		check("other popups still work", true, client.getToasts().getToast(SystemToast.class, SystemToast.SystemToastId.PERIODIC_NOTIFICATION) != null);

		EarlyStart.LOG.info("[JSettings SelfTest] DONE pass={} fail={}", pass, fail);
	}
}
