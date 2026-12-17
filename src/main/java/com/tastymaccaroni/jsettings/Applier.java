package com.tastymaccaroni.jsettings;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/** Writes the lines of jsettings.txt into the game's files. Plain Java: it runs before any Minecraft class loads. */
final class Applier {
	private Applier() {}

	/** options.txt data version of Minecraft 1.20.1; without it the game "upgrades" the file from an ancient format. */
	private static final String DATA_VERSION = "3465";
	private static final String OPTIONS = "options.txt";

	record Setting(String modId, String file, String key, String value) {
		String id() { return file + "|" + key + ":" + value; }
	}

	static List<Setting> parse(List<String> lines) {
		List<Setting> out = new ArrayList<>();
		String mod = "minecraft", file = OPTIONS;
		for (String raw : lines) {
			String line = raw.strip();
			if (line.isEmpty() || line.startsWith("#")) continue;
			if (line.startsWith("[") && line.endsWith("]")) {
				String[] head = line.substring(1, line.length() - 1).strip().split("\\s+", 2);
				mod = head[0];
				file = head.length > 1 ? head[1] : OPTIONS;
				continue;
			}
			int colon = line.indexOf(':');
			if (colon > 0) out.add(new Setting(mod, file, line.substring(0, colon).strip(), line.substring(colon + 1).strip()));
		}
		return out;
	}

	/** Applies every setting not yet applied in this pack and returns the ones applied now. */
	static List<Setting> apply(Path gameDir, List<Setting> settings, Predicate<String> modLoaded) throws IOException {
		Path record = gameDir.resolve("config/jsettings-applied.txt");
		Set<String> done = Files.exists(record) ? new LinkedHashSet<>(Files.readAllLines(record)) : new LinkedHashSet<>();

		Map<String, List<Setting>> byFile = new LinkedHashMap<>();
		for (Setting s : settings) {
			if (Arrays.stream(s.modId().split("\\|")).noneMatch(modLoaded)) continue;
			// a deleted file went back to defaults, so its lines count as not applied
			if (done.contains(s.id()) && Files.exists(gameDir.resolve(s.file()))) continue;
			byFile.computeIfAbsent(s.file(), f -> new ArrayList<>()).add(s);
		}

		List<Setting> applied = new ArrayList<>();
		for (Map.Entry<String, List<Setting>> e : byFile.entrySet()) {
			Path target = gameDir.resolve(e.getKey());
			if (e.getKey().equals(OPTIONS)) writeOptions(target, e.getValue());
			else if (e.getKey().endsWith(".toml")) writeToml(target, e.getValue());
			else writeJson(target, e.getValue());
			applied.addAll(e.getValue());
		}
		if (!applied.isEmpty()) {
			for (Setting s : applied) {
				// forget older values of the same setting, so changing a value back later applies again
				done.removeIf(id -> id.startsWith(s.file() + "|" + s.key() + ":"));
				done.add(s.id());
			}
			Files.createDirectories(record.getParent());
			Files.write(record, done);
		}
		return applied;
	}

	private static void writeOptions(Path file, List<Setting> settings) throws IOException {
		Map<String, String> options = new LinkedHashMap<>();
		if (Files.exists(file)) {
			for (String line : Files.readAllLines(file)) {
				int colon = line.indexOf(':');
				if (colon > 0) options.put(line.substring(0, colon), line.substring(colon + 1));
			}
		}
		if (!options.containsKey("version")) {
			Map<String, String> withVersion = new LinkedHashMap<>();
			withVersion.put("version", DATA_VERSION);
			withVersion.putAll(options);
			options = withVersion;
		}
		for (Setting s : settings) options.put(s.key(), s.value());
		List<String> out = new ArrayList<>();
		options.forEach((k, v) -> out.add(k + ":" + v));
		Files.write(file, out);
	}

	/** Keys are "table.name.key". Edits line by line so everything else in the file stays as it was. */
	private static void writeToml(Path file, List<Setting> settings) throws IOException {
		// a new file states Essential's current config version, so its old-format upgrades are skipped
		List<String> lines = new ArrayList<>(Files.exists(file) ? Files.readAllLines(file) : List.of("[__meta]", "\tversion = 13"));
		for (Setting s : settings) {
			int dot = s.key().lastIndexOf('.');
			String header = "[" + s.key().substring(0, dot) + "]", key = s.key().substring(dot + 1);
			int table = 0;
			while (table < lines.size() && !lines.get(table).strip().equals(header)) table++;
			if (table == lines.size()) {
				lines.add("");
				table = lines.size();
				lines.add(header);
			}
			int at = table + 1;
			while (at < lines.size() && !lines.get(at).strip().startsWith("[") && !lines.get(at).strip().matches(Pattern.quote(key) + "\\s*=.*")) at++;
			String line = "\t\t" + key + " = " + s.value();
			if (at < lines.size() && !lines.get(at).strip().startsWith("[")) lines.set(at, line);
			else lines.add(table + 1, line);
		}
		Files.createDirectories(file.getParent());
		Files.write(file, lines);
	}

	private static void writeJson(Path file, List<Setting> settings) throws IOException {
		JsonObject json = new JsonObject();
		if (Files.exists(file)) {
			try {
				json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
			} catch (RuntimeException broken) {
				// unreadable config: the mod would reset it anyway
			}
		}
		for (Setting s : settings) json.addProperty(s.key(), s.value());
		Files.createDirectories(file.getParent());
		Files.writeString(file, new GsonBuilder().setPrettyPrinting().create().toJson(json));
	}
}
