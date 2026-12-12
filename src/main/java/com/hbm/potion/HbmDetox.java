package com.hbm.potion;

import java.util.HashSet;
import java.util.Set;

import com.hbm.config.PotionConfig;

import net.minecraft.potion.Potion;

public class HbmDetox {

	public static final Set<Potion> blacklistedPotions = new HashSet<>();
	public static Potion viral;

	public static void init() {
		blacklistedPotions.clear();
		for (String s : PotionConfig.potionBlacklist) {
			Potion p = Potion.getPotionFromResourceLocation(s);
			if (p != null) {
				blacklistedPotions.add(p);
			}
		}
	}

	public static boolean isBlacklisted(Potion p) {
		return blacklistedPotions.contains(p);
	}
}
