package com.haloofwar.engine.events;

import com.haloofwar.common.enumerators.EnemyType;

public class SpawnedEnemyEvent {
	public final EnemyType type;
	public final float x;
	public final float y;
	
	public SpawnedEnemyEvent(EnemyType type, float x, float y) {
		this.type = type;
		this.x = x;
		this.y = y;
	}
	
	
}
