package com.cluesim;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import lombok.extern.slf4j.Slf4j;

/**
 * Each /rewards/{tier}.json file is a JSON array of:
 *   {"itemId": int, "name": string, "weight": long, "unique": boolean}
 *
 * "weight" is the item's relative weight within the main reward table
 * (higher = more common). "unique" items are treated as a separate rare
 * pool the simulator rolls for independently each casket open, rather
 * than competing with the main table weights.
 *
 * The bundled files only contain a handful of seed entries so the
 * project runs out of the box. Replace with real weights sourced from
 * the wiki reward-table pages (they list drop rates per item, which you
 * can convert to relative integer weights) for a simulator that actually
 * reflects real odds.
 */
@Slf4j
public class RewardTableLoader
{
	public static List<RewardItem> load(ClueTier tier)
	{
		String path = "/rewards/" + tier.getResourceKey() + ".json";
		List<RewardItem> result = new ArrayList<>();

		try (InputStream is = RewardTableLoader.class.getResourceAsStream(path))
		{
			if (is == null)
			{
				log.warn("No reward table found for {} at {}", tier, path);
				return result;
			}

			JsonArray arr = JsonParser.parseReader(new InputStreamReader(is, StandardCharsets.UTF_8)).getAsJsonArray();
			for (JsonElement el : arr)
			{
				JsonObject obj = el.getAsJsonObject();
				int itemId = obj.get("itemId").getAsInt();
				String name = obj.get("name").getAsString();
				long weight = obj.has("weight") ? obj.get("weight").getAsLong() : 1;
				boolean unique = obj.has("unique") && obj.get("unique").getAsBoolean();
				result.add(new RewardItem(itemId, name, weight, unique));
			}
		}
		catch (IOException e)
		{
			log.warn("Failed to load reward table for {}", tier, e);
		}

		return result;
	}
}
