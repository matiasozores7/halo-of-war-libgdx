package com.haloofwar.engine.events;

import com.haloofwar.common.enumerators.ObjectType;
import com.haloofwar.common.enumerators.PlayerType;

public class SellObjectRequestEvent {
	public final PlayerType player;
	public final ObjectType object;

	
	public SellObjectRequestEvent(PlayerType player, ObjectType object) {
		this.player = player;
		this.object = object;
	}
}
