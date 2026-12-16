package com.haloofwar.game.systems;

import com.haloofwar.engine.events.CollisionEvent;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.engine.events.online.TalkEventOnline;
import com.haloofwar.game.components.PlayerComponent;
import com.haloofwar.game.components.VillagerComponent;

public class TalkSystem extends EventEntitySystem {
	public TalkSystem(EventBus bus) {
		super(bus);
		this.bus.subscribe(CollisionEvent.class, this::onCollision);
	}

	private void onCollision(CollisionEvent event) {
		if(event.a.hasComponent(PlayerComponent.class) && event.b.hasComponent(VillagerComponent.class)) {
	        PlayerComponent player = event.a.getComponent(PlayerComponent.class);
	        VillagerComponent villager = event.b.getComponent(VillagerComponent.class);
	        
			if(player.isInteracting) {
				this.bus.publish(new TalkEventOnline(player.type, villager.npcType));
			}
		}
		
	}

}