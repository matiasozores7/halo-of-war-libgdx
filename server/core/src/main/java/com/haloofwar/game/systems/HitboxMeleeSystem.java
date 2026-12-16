package com.haloofwar.game.systems;

import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.CollisionEvent;
import com.haloofwar.engine.events.DamageEvent;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.engine.events.MeleeAttackEvent;
import com.haloofwar.engine.events.NewEntityEvent;
import com.haloofwar.engine.utils.RandomUtils;
import com.haloofwar.game.components.CollisionComponent;
import com.haloofwar.game.components.MeleeAttackComponent;
import com.haloofwar.game.components.PlayerComponent;
import com.haloofwar.game.components.TransformComponent;

public class HitboxMeleeSystem extends EventSystem {

    public HitboxMeleeSystem(EventBus bus) {
    	super(bus);
        this.listenerManager.add(bus, MeleeAttackEvent.class, this::generateHitbox);
        this.listenerManager.add(bus, CollisionEvent.class, this::onCollision);
    }
    
    private void onCollision(CollisionEvent event) {
        if (event.a.hasComponent(MeleeAttackComponent.class)) {
            this.applyMeleeDamage(event.a, event.b);
        }
        if (event.b.hasComponent(MeleeAttackComponent.class)) {
        	this.applyMeleeDamage(event.b, event.a);
        }
    }
    
    private void applyMeleeDamage(Entity source, Entity target) {
        
    	if(!source.hasComponent(MeleeAttackComponent.class)) {
    		return;
    	}
    	
    	final MeleeAttackComponent mac = source.getComponent(MeleeAttackComponent.class);
    	
        if (!mac.active) {
        	return;
        }
    	
    	if(mac.source.hasComponent(PlayerComponent.class) && target.hasComponent(PlayerComponent.class)) {
    		return;
    	}
    	
    	MeleeAttackComponent melee = source.getComponent(MeleeAttackComponent.class);
    	
    	if(!target.hasComponent(TransformComponent.class)) {
    		System.out.println("Ha ocurrido un error al aplicar daño a una entidad... | HitboxMeleeSystem");
    		return;
    	}
    	
    	TransformComponent tcTarget = target.getComponent(TransformComponent.class);
        if(tcTarget.identifier == melee.sourceIdentifier) {
        	return;
        }
        
        mac.active = false;
        
        this.bus.publish(new DamageEvent(target, melee.damage, source));
    }

    private void generateHitbox(MeleeAttackEvent event) {
        float centerX = event.x + event.width / 2;
        float centerY = event.y + event.height / 2;

        Entity hitbox = new Entity();
        hitbox.addComponent(new TransformComponent(RandomUtils.generateUniqueId(), centerX - event.range / 2, centerY - event.range / 2, event.range, event.range));
        hitbox.addComponent(new CollisionComponent(event.range, event.range, centerX, centerY));
        hitbox.addComponent(new MeleeAttackComponent(event.source, event.identifier, event.damage));

        this.bus.publish(new NewEntityEvent(hitbox));
    }
}
