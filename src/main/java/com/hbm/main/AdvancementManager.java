package com.hbm.main;

import org.apache.logging.log4j.Level;

import com.hbm.lib.RefStrings;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.PlayerAdvancements;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;

public class AdvancementManager {

	public static Advancement root;

	public static Advancement horizonsStart;
	public static Advancement horizonsEnd;
	public static Advancement soyuz;
	public static Advancement achRadPoison;
	public static Advancement achRadDeath;

	public static Advancement achSacrifice;
	public static Advancement achPotato;
	public static Advancement achSpace;
	public static Advancement achFOEQ;
	public static Advancement achFiend;
	public static Advancement achFiend2;
	public static Advancement bobMetalworks;
	public static Advancement bobAssembly;
	public static Advancement bobChemistry;
	public static Advancement bobOil;
	public static Advancement bobNuclear;
	public static Advancement bobHidden;
	public static Advancement achStratum;
	public static Advancement achMeltdown;
	public static Advancement achOmega12;
	public static Advancement digammaSee;
	public static Advancement digammaFeel;
	public static Advancement digammaKnow;
	public static Advancement digammaKauaiMoho;
	public static Advancement achSomeWounds;
	public static Advancement progress_dfc;
	public static Advancement progress_rbmk_boom;

	public static Advancement bossCreeper;
	public static Advancement bossMeltdown;
	public static Advancement bossMaskman;
	public static Advancement bossWorm;
	public static Advancement bossUFO;

	private static Advancement get(net.minecraft.advancements.AdvancementManager adv, String name) {
		return adv.getAdvancement(new ResourceLocation(RefStrings.MODID, name));
	}

	public static void init(MinecraftServer serv) {
		if (serv == null) {
			return;
		}
		net.minecraft.advancements.AdvancementManager adv = serv.getAdvancementManager();

		root = get(adv, "root");
		achSpace = get(adv, "space");
		bobMetalworks = get(adv, "bobmetalworks");
		bobAssembly = get(adv, "bobassembly");
		bobChemistry = get(adv, "bobchemistry");
		bobOil = get(adv, "boboil");
		bobNuclear = get(adv, "bobnuclear");
		bobHidden = get(adv, "bobhidden");
		achSacrifice = get(adv, "achsacrifice");
		achPotato = get(adv, "achpotato");
		achFOEQ = get(adv, "achfoeq");
		achFiend = get(adv, "achfiend");
		achFiend2 = get(adv, "achfiend2");
		horizonsStart = get(adv, "horizonsstart");
		horizonsEnd = get(adv, "horizonsend");
		soyuz = get(adv, "soyuz");
		achRadPoison = get(adv, "achradpoison");
		achRadDeath = get(adv, "achraddeath");
		achStratum = get(adv, "achstratum");
		achMeltdown = get(adv, "achmeltdown");
		achOmega12 = get(adv, "achomega12");
		digammaSee = get(adv, "digammasee");
		digammaFeel = get(adv, "digammafeel");
		digammaKnow = get(adv, "digammaknow");
		digammaKauaiMoho = get(adv, "digammakauaimoho");
		achSomeWounds = get(adv, "achsomewounds");
		progress_dfc = get(adv, "progress_dfc");
		progress_rbmk_boom = get(adv, "progress_rbmk_boom");

		bossCreeper = get(adv, "bosscreeper");
		bossMeltdown = get(adv, "bossmeltdown");
		bossMaskman = get(adv, "bossmaskman");
		bossWorm = get(adv, "bossworm");
		bossUFO = get(adv, "bossufo");
	}

	public static void grantAchievement(EntityPlayerMP player, Advancement a) {
		if (player == null) {
			return;
		}
		if (a == null) {
			MainRegistry.logger.log(Level.ERROR, "Failed to grant null advancement! This should never happen.");
			return;
		}
		PlayerAdvancements advancements = player.getAdvancements();
		for (String s : advancements.getProgress(a).getRemaningCriteria()) {
			advancements.grantCriterion(a, s);
		}
	}

	public static void grantAchievement(EntityPlayer player, Advancement a) {
		if (player instanceof EntityPlayerMP) {
			grantAchievement((EntityPlayerMP) player, a);
		}
	}

	public static boolean hasAdvancement(EntityPlayer player, Advancement a) {
		if (player == null) {
			return false;
		}
		if (a == null) {
			MainRegistry.logger.log(Level.ERROR, "Failed to test null advancement! This should never happen.");
			return false;
		}
		if (player instanceof EntityPlayerMP) {
			return ((EntityPlayerMP) player).getAdvancements().getProgress(a).isDone();
		}
		return false;
	}
}
