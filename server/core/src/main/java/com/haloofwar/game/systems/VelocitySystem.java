package com.haloofwar.game.systems;

import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.engine.events.online.UpdateVelocityEventOnline;
import com.haloofwar.game.components.MovementComponent;
import com.haloofwar.game.components.TransformComponent;
import com.haloofwar.interfaces.Updatable;

public class VelocitySystem extends EntitySystem implements Updatable {

    public VelocitySystem(EventBus bus) {
        super(bus);
    }

    @Override
    public void register(Entity entity) {
        if (entity.hasComponent(MovementComponent.class)) {
            super.register(entity);
        }
    }

    @Override
    public void update(float delta) {
        for (Entity entity : this.entities) {

            MovementComponent mc = entity.getComponent(MovementComponent.class);
            TransformComponent tc = entity.getComponent(TransformComponent.class);

            if (mc != null && tc != null) {
                mc.reduceDuration(delta);

                if (mc.hasChanged()) {
                    this.bus.publish(
                        new UpdateVelocityEventOnline(
                            tc.identifier,
                            mc.getCurrentSpeed(),
                            mc.getSpeedDuration()
                        )
                    );
                }
            }
        }
    }
}
