package com.hbm.inventory.control_panel;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.hbm.lib.RefStrings;

import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent.Phase;
import net.minecraftforge.fml.common.gameevent.TickEvent.WorldTickEvent;

@Mod.EventBusSubscriber(modid = RefStrings.MODID)
public class ControlEventSystem {

	private static final Map<World, ControlEventSystem> systems = new HashMap<>();

	private final Set<IControllable> allControllables = new HashSet<>();
	private final Set<IControllable> tickables = new HashSet<>();
	private final Map<String, Map<BlockPos, IControllable>> controllablesByEventName = new HashMap<>();
	private final Map<BlockPos, Set<IControllable>> positionSubscriptions = new HashMap<>();

	public void addControllable(IControllable c) {
		if (!allControllables.add(c)) {
			return;
		}
		for (String s : c.getInEvents()) {
			if ("tick".equals(s)) {
				tickables.add(c);
				continue;
			}
			controllablesByEventName.computeIfAbsent(s, k -> new HashMap<>()).put(c.getControlPos(), c);
		}
	}

	public void removeControllable(IControllable c) {
		if (!allControllables.remove(c)) {
			return;
		}
		for (String s : c.getInEvents()) {
			if ("tick".equals(s)) {
				tickables.remove(c);
				continue;
			}
			Map<BlockPos, IControllable> map = controllablesByEventName.get(s);
			if (map != null) {
				map.values().remove(c);
			}
		}
	}

	public boolean isValid(IControllable c) {
		return allControllables.contains(c);
	}

	public void subscribeTo(IControllable subscriber, IControllable target) {
		subscribeTo(subscriber, target.getControlPos());
	}

	public void subscribeTo(IControllable subscriber, BlockPos target) {
		positionSubscriptions.computeIfAbsent(target, k -> new HashSet<>()).add(subscriber);
	}

	public void unsubscribeFrom(IControllable subscriber, IControllable target) {
		unsubscribeFrom(subscriber, target.getControlPos());
	}

	public void unsubscribeFrom(IControllable subscriber, BlockPos target) {
		Set<IControllable> subs = positionSubscriptions.get(target);
		if (subs != null) {
			subs.remove(subscriber);
			if (subs.isEmpty()) {
				positionSubscriptions.remove(target);
			}
		}
	}

	public void broadcastEvent(BlockPos from, ControlEvent evt, BlockPos pos) {
		Map<BlockPos, IControllable> map = controllablesByEventName.get(evt.name);
		if (map == null) {
			return;
		}
		IControllable c = map.get(pos);
		if (c != null) {
			c.receiveEvent(from, evt);
		}
	}

	public void broadcastEvent(BlockPos from, ControlEvent evt, Collection<BlockPos> positions) {
		Map<BlockPos, IControllable> map = controllablesByEventName.get(evt.name);
		if (map == null) {
			return;
		}
		if (positions == null) {
			for (IControllable c : map.values()) {
				c.receiveEvent(from, evt);
			}
		} else {
			for (BlockPos pos : positions) {
				IControllable c = map.get(pos);
				if (c != null) {
					c.receiveEvent(from, evt);
				}
			}
		}
	}

	public void broadcastEvent(BlockPos from, ControlEvent c) {
		broadcastEvent(from, c, (Collection<BlockPos>) null);
	}

	public void broadcastToSubscribed(IControllable ctrl, ControlEvent evt) {
		BlockPos ctrlPos = ctrl.getControlPos();
		Set<IControllable> subscribed = positionSubscriptions.get(ctrlPos);
		if (subscribed == null) {
			return;
		}
		for (IControllable sub : subscribed) {
			sub.receiveEvent(ctrlPos, evt);
		}
	}

	public static ControlEventSystem get(World w) {
		return systems.computeIfAbsent(w, k -> new ControlEventSystem());
	}

	@SubscribeEvent
	public static void tick(WorldTickEvent evt) {
		if (evt.phase != Phase.START) {
			return;
		}
		ControlEventSystem s = systems.get(evt.world);
		if (s != null && !s.tickables.isEmpty()) {
			ControlEvent tickEvt = ControlEvent.newEvent("tick").setVar("time", evt.world.getTotalWorldTime());
			for (IControllable c : s.tickables) {
				c.receiveEvent(c.getControlPos(), tickEvt);
			}
		}
	}

	@SubscribeEvent
	public static void worldUnload(WorldEvent.Unload evt) {
		systems.remove(evt.getWorld());
	}
}
