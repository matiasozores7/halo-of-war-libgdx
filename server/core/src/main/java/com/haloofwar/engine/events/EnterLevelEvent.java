package com.haloofwar.engine.events;

import com.haloofwar.common.enumerators.LevelSceneType;

public class EnterLevelEvent {
	public final LevelSceneType type;
	public final float x;
	public final float y;
	
	public EnterLevelEvent(LevelSceneType type, float x, float y) {
		this.type = type;
		this.x = x;
		this.y = y;
	}
}
