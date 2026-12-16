package com.haloofwar.game.components;

import com.haloofwar.common.enumerators.PowerUpType;

public class PowerUpComponent implements Component {
	public PowerUpType type;
	public int amount;
	public float duration; 

	public PowerUpComponent(PowerUpType type, int amount, float duration) {
		this.type = type;
		this.amount = amount;
		this.duration = duration;
	}
	
	public PowerUpComponent(PowerUpType type, int amount) {
		this(type, amount, -1);
	}
}
