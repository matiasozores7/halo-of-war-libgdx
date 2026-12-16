package com.haloofwar.game.factories;

import com.badlogic.gdx.math.Rectangle;
import com.haloofwar.common.enumerators.AnimatedObject;
import com.haloofwar.common.managers.TextureManager;
import com.haloofwar.engine.Entity;
import com.haloofwar.game.config.ComponentPresets;

public final class PortalFactory {
    public static Entity create(final Rectangle rectangle, final TextureManager texture, final String TELEPORTATION_TARGET, AnimatedObject animation) {
        final Entity entity = new Entity();
        entity.addComponent(ComponentPresets.createTransform(-1, rectangle.x, rectangle.y, 64, 64));
        entity.addComponent(ComponentPresets.createCollision(rectangle.width, rectangle.height));
        entity.addComponent(ComponentPresets.createPortal(TELEPORTATION_TARGET));
        return entity;
    }
}
