package com.haloofwar.game.systems.weapons;

import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.engine.events.MeleeAttackEvent;
import com.haloofwar.game.components.MeleeWeaponComponent;
import com.haloofwar.game.components.TransformComponent;
import com.haloofwar.interfaces.WeaponBehavior;

public class MeleeWeaponBehavior implements WeaponBehavior {

    @Override
    public void update(Entity owner, Entity weapon, float delta, EventBus bus) {
        MeleeWeaponComponent melee = weapon.getComponent(MeleeWeaponComponent.class);
        TransformComponent t = owner.getComponent(TransformComponent.class);

        if (melee.cooldownTimer > 0f) {
            melee.cooldownTimer -= delta;
            return;
        }

        if (!melee.wantsToSwing) {
        	return;
        }
        
        
        if(!owner.hasComponent(TransformComponent.class)) {
        	System.out.println("Ha ocurrido un problema al aplicar un ataque melee... | MeleeWeaponBehavior");
        	return;
        }
        
        final int identifier = owner.getComponent(TransformComponent.class).identifier;   
        
        melee.cooldownTimer = melee.fireCooldown;
        melee.wantsToSwing = false;
        bus.publish(new MeleeAttackEvent(owner, identifier, t.x, t.y, t.width, t.height, melee.damage, melee.range));  
    }
}

