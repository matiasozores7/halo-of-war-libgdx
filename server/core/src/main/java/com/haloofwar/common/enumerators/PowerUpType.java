package com.haloofwar.common.enumerators;

import com.haloofwar.engine.utils.RandomUtils;
import com.haloofwar.interfaces.EntityDescriptor;

public enum PowerUpType implements EntityDescriptor {
	SOBRE_ESCUDO("Sobre-escudo", "images/objects/shield.png", 50, -1f),
	VELOCIDAD_EXTRA("Velocidad Extra", "images/objects/camuflaje.png", 250, 10f);
	
	private final String name;
	private final String path;
	private final int amount;
	private final float duration;
	
	private PowerUpType(final String name, final String path, final int amount, final float duration) {
		this.name = name;
		this.path = path;
		this.amount = amount;
		this.duration = duration;
	}
	
	@Override
	public String getName() {
		return this.name;
	}
	@Override
	public String getPath() {
		return this.path;
	}

	public int getAmount() {
		return this.amount;
	}
	
	public float getDuration() {
		return this.duration;
	}
	
	public static PowerUpType generate() {
		return PowerUpType.values()[RandomUtils.generateInt(PowerUpType.values().length)];
	}
}
