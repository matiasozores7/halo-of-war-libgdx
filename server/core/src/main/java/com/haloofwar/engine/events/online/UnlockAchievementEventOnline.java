package com.haloofwar.engine.events.online;

import com.haloofwar.common.enumerators.AchievementType;

public class UnlockAchievementEventOnline {
	public final AchievementType achievement;
	
	public UnlockAchievementEventOnline(final AchievementType achievement) {
		this.achievement = achievement;
	}
}
