package com.haloofwar.game.systems;

import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.CollisionEvent;
import com.haloofwar.engine.events.DamageEvent;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.engine.events.RemoveEntityEvent;
import com.haloofwar.engine.events.online.RemoveEntityEventOnline;
import com.haloofwar.game.components.BulletComponent;
import com.haloofwar.game.components.EnemyComponent;
import com.haloofwar.game.components.HealthComponent;
import com.haloofwar.game.components.PlayerComponent;
import com.haloofwar.game.components.PowerUpComponent;
import com.haloofwar.game.components.StockComponent;
import com.haloofwar.game.components.TransformComponent;

public class BulletCollisionSystem extends EventSystem {
	
    public BulletCollisionSystem(EventBus bus) {
        super(bus);
        this.listenerManager.add(bus, CollisionEvent.class, this::onCollision);
    }
    
    private void onCollision(CollisionEvent event) {
        Entity bulletEntity = null;
        Entity targetEntity = null;
        
        if (event.a.hasComponent(BulletComponent.class)) {
            bulletEntity = event.a;
            targetEntity = event.b;
        } else if (event.b.hasComponent(BulletComponent.class)) {
            bulletEntity = event.b;
            targetEntity = event.a;
        }

        if (bulletEntity == null) {
        	return;
        }
        
        final BulletComponent bulletComp = bulletEntity.getComponent(BulletComponent.class);
        if(bulletComp.source.equals(targetEntity) || 
        		(targetEntity.hasComponent(EnemyComponent.class) && bulletComp.source.hasComponent(EnemyComponent.class)) ||
        		(targetEntity.hasComponent(PlayerComponent.class) && bulletComp.source.hasComponent(PlayerComponent.class)) ||
        		(targetEntity.hasComponent(StockComponent.class) || (targetEntity.hasComponent(PowerUpComponent.class)))) {
        	return;
        }
        
        if (!bulletComp.active) {
        	return;
        }
        
        if(targetEntity.hasComponent(BulletComponent.class)) {
        	return;
        }


        bulletComp.active = false;
        
        final TransformComponent transformComp = bulletEntity.getComponent(TransformComponent.class);

        this.bus.publish(new RemoveEntityEvent(bulletEntity));
        this.bus.publish(new RemoveEntityEventOnline(transformComp.identifier));
        
        if (targetEntity.hasComponent(HealthComponent.class)) {
            this.bus.publish(new DamageEvent(targetEntity, bulletComp.DAMAGE, bulletEntity)); 
        }
    }

	@Override
	public void dispose() {
		this.listenerManager.clear();
	}
}
