package com.haloofwar.interfaces;

import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.game.components.Component;

public interface WeaponBehavior extends Component {
	void update(Entity owner, Entity weapon, float delta, EventBus bus);
}
