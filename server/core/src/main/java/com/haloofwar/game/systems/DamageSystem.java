package com.haloofwar.game.systems;

import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.DamageEvent;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.engine.events.RemoveEntityEvent;
import com.haloofwar.engine.events.online.RemoveEntityEventOnline;
import com.haloofwar.engine.events.online.UpdateHealthEventOnline;
import com.haloofwar.game.components.HealthComponent;
import com.haloofwar.game.components.TransformComponent;

public class DamageSystem extends EventSystem {

    public DamageSystem(EventBus bus) {
        super(bus);
        this.listenerManager.add(bus, DamageEvent.class, this::onDamage);
    }

    private void onDamage(DamageEvent event) {
        final Entity target = event.target;

        if (!target.hasComponent(HealthComponent.class)) {
        	return;
        }
        
        final HealthComponent health = target.getComponent(HealthComponent.class);
        health.affectHealth(event.amount);
        
        final TransformComponent tc = target.getComponent(TransformComponent.class);

 

        this.bus.publish(new UpdateHealthEventOnline(tc.identifier, health.getCurrentHealth(), health.getShield(), 0f));

        if (!health.isAlive()) {
        	this.bus.publish(new RemoveEntityEvent(target));
        	this.bus.publish(new RemoveEntityEventOnline(tc.identifier));
        }
    }
}
