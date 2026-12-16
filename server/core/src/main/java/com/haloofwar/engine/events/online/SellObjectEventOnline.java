package com.haloofwar.engine.events.online;

import com.haloofwar.common.enumerators.ObjectType;
import com.haloofwar.common.enumerators.PlayerType;

public class SellObjectEventOnline {
	public final PlayerType player;
	public final ObjectType object;
	public final int amount;
	
	public SellObjectEventOnline(PlayerType player, ObjectType object, final int amount) {
		this.player = player;
		this.object = object;
		this.amount = amount;
	}
}
