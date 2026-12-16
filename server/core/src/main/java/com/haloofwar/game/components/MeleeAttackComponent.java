package com.haloofwar.game.components;

import com.haloofwar.engine.Entity;

public class MeleeAttackComponent implements Component{
	public Entity source;
	public int damage;
	public final int sourceIdentifier;
	public boolean active = true;
	
	public MeleeAttackComponent(final Entity source, final int sourceIdentifier, int damage) {
		this.sourceIdentifier = sourceIdentifier;
		this.damage = damage;
		this.source = source;
	}
	
	
}
