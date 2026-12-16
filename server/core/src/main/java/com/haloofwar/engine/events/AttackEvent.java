package com.haloofwar.engine.events;

import com.haloofwar.common.enumerators.PlayerType;

public class AttackEvent {
	public final PlayerType type;
	public final boolean isPressed;
	public final int x, y;
	
	public AttackEvent(PlayerType type, boolean isPressed, final int x, final int y) {
		this.type = type;
		this.isPressed = isPressed;
		this.x = x; 
		this.y = y;
	}
}
