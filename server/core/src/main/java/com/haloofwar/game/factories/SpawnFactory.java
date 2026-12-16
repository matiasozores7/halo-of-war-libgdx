package com.haloofwar.game.factories;

import com.badlogic.gdx.math.Rectangle;
import com.haloofwar.engine.Entity;
import com.haloofwar.game.config.ComponentPresets;

public final class SpawnFactory {
    public static Entity createZone(final Rectangle rectangle) {
    	final Entity entity = new Entity();
    	entity.addComponent(ComponentPresets.createTransform(-1, rectangle.x, rectangle.y, rectangle.width, rectangle.height));
    	entity.addComponent(ComponentPresets.createSpawn());
        return entity;
    }
}
