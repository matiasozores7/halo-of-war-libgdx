package com.haloofwar.engine.events.online;

public class UpdateHealthEventOnline {
	public final int identifier;
	public final int currentHealth;
	public final int currentShield;
	public final float visibility;
	
	public UpdateHealthEventOnline(int identifier, final int currentHealth, final int currentShield, final float visibility) {
		this.identifier = identifier;
		this.currentHealth = currentHealth;
		this.currentShield = currentShield;
		this.visibility = visibility;
	}
}
