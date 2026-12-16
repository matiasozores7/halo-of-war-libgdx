package com.haloofwar.engine.events.online;

import com.haloofwar.common.enumerators.PlayerType;

public class AttackEventOnline {
	public final PlayerType type;
	public final boolean isPressed;
	
	public AttackEventOnline(PlayerType type, boolean isPressed) {
		this.type = type;
		this.isPressed = isPressed;
	}
}
