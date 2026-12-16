package com.haloofwar.game.systems;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.game.components.RenderComponent;
import com.haloofwar.game.components.TransformComponent;
import com.haloofwar.interfaces.Renderable;

public class RenderSystem extends EntitySystem implements Renderable {

    private final SpriteBatch batch;

    public RenderSystem(EventBus bus, SpriteBatch batch) {
        super(bus);
        this.batch = batch;
    }

    @Override
    public void register(Entity e) {
        if (e.hasComponent(TransformComponent.class) &&
            e.hasComponent(RenderComponent.class)) {
            super.register(e);
        }
    }

    @Override
    public void render() {
        for (Entity entity : this.entities) {
            TransformComponent transform = entity.getComponent(TransformComponent.class);
            RenderComponent render = entity.getComponent(RenderComponent.class);

            if (transform != null && render != null && render.texture != null) {
                this.batch.draw(
                    render.texture,
                    transform.x,
                    transform.y,
                    transform.width / 2f,
                    transform.height / 2f,
                    transform.width,
                    transform.height,
                    1f,
                    1f,
                    render.angle,
                    0,
                    0,
                    render.texture.getWidth(),
                    render.texture.getHeight(),
                    false,
                    false
                );
            }
        }
    }
}
