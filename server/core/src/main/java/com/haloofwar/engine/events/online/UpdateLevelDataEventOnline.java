package com.haloofwar.engine.events.online;

public class UpdateLevelDataEventOnline {
	public final int enemiesDefeated;
	public final int wavesPassed;
	
	public UpdateLevelDataEventOnline(int enemiesDefeated, int wavesPassed) {
		this.enemiesDefeated = enemiesDefeated;
		this.wavesPassed = wavesPassed;
	}
}
