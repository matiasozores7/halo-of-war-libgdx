package com.haloofwar.game.systems;

import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.engine.events.PeacefulEvent;
import com.haloofwar.game.components.EquipmentComponent;
import com.haloofwar.game.systems.weapons.FireArmBehavior;
import com.haloofwar.game.systems.weapons.MeleeWeaponBehavior;
import com.haloofwar.interfaces.Updatable;
import com.haloofwar.interfaces.WeaponBehavior;

public class WeaponSystem extends EventEntitySystem implements Updatable {
    private boolean isPeace = true;
    
    public WeaponSystem(EventBus bus) {
        super(bus);
        this.bus.subscribe(PeacefulEvent.class, this::onPeaceful);
    }

    @Override
    public void register(Entity e) {
        if (e.hasComponent(EquipmentComponent.class)) {
            super.register(e);
        }
    }

    @Override
    public void update(float delta) {
        if (this.isPeace) {
            return;
        }

        for (Entity entity : this.entities) {
            EquipmentComponent eq = entity.getComponent(EquipmentComponent.class);

            if (eq != null && eq.currentWeapon != null) {
                Entity weapon = eq.currentWeapon;

                WeaponBehavior behavior = weapon.getComponent(FireArmBehavior.class);

                if (behavior == null) {
                    behavior = weapon.getComponent(MeleeWeaponBehavior.class);
                }

                if (behavior != null) {
                    behavior.update(entity, weapon, delta, this.bus);
                }
            }
        }
    }
    
    private void onPeaceful(PeacefulEvent event) {
        this.isPeace = event.isPeaceful;
    }
}
