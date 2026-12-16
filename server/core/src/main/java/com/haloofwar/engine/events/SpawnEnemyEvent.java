package com.haloofwar.engine.events;

import com.haloofwar.common.enumerators.EnemyType;

public class SpawnEnemyEvent {
	public final EnemyType type;

	public SpawnEnemyEvent(EnemyType type) {
		this.type = type;
	}
}
