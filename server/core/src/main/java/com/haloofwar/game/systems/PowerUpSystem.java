package com.haloofwar.game.systems;

import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.engine.events.PowerUpCollectedEvent;
import com.haloofwar.engine.events.online.UpdateHealthEventOnline;
import com.haloofwar.game.components.HealthComponent;
import com.haloofwar.game.components.MovementComponent;
import com.haloofwar.game.components.PowerUpComponent;
import com.haloofwar.game.components.TransformComponent;
import com.haloofwar.game.components.VisibilityComponent;

public class PowerUpSystem extends EventSystem {
	
    public PowerUpSystem(EventBus bus) {
    	super(bus);
        this.listenerManager.add(bus, PowerUpCollectedEvent.class, this::onPowerUpCollected);
    }

    private void onPowerUpCollected(PowerUpCollectedEvent event) {
       Entity player = event.player;
       final PowerUpComponent powerUpComp = event.powerUp.getComponent(PowerUpComponent.class);
       
       switch (powerUpComp.type) {
		case SOBRE_ESCUDO:
			TransformComponent tc = player.getComponent(TransformComponent.class);
			VisibilityComponent vc = player.getComponent(VisibilityComponent.class);
			HealthComponent healthComp = player.getComponent(HealthComponent.class);
			healthComp.setShield(powerUpComp.amount);
	        this.bus.publish(new UpdateHealthEventOnline(tc.identifier, healthComp.getCurrentHealth(), healthComp.getShield(), vc.getInvisibleDuration()));
			break;
		
		case VELOCIDAD_EXTRA:
			MovementComponent mc = player.getComponent(MovementComponent.class);
			mc.setTemporarySpeed(powerUpComp.amount, powerUpComp.duration);
			break;
		default:
			System.out.println("Ha ocurrido un error al recoger el power up");
			break;
		}
    }
}
