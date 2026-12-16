package com.haloofwar.game.systems;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.badlogic.gdx.math.Rectangle;
import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.CollisionEvent;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.engine.events.RemoveEntityEvent;
import com.haloofwar.engine.events.online.RemoveEntityEventOnline;
import com.haloofwar.game.components.CollisionComponent;
import com.haloofwar.game.components.MeleeAttackComponent;
import com.haloofwar.game.components.TransformComponent;
import com.haloofwar.interfaces.Updatable;

public class CollisionSystem extends EntitySystem implements Updatable {

    private static final int CELL_SIZE = 64;

    public CollisionSystem(EventBus bus) {
        super(bus);
    }

    @Override
    public void register(Entity e) {
        if (e.hasComponent(CollisionComponent.class) && e.hasComponent(TransformComponent.class)) {
            super.register(e);
        }
    }

    @Override
    public void update(float delta) {
        ArrayList<Entity> snapshot = new ArrayList<>(this.entities);
        Map<Long, List<Entity>> spatialGrid = new HashMap<>();

        for (Entity entity : snapshot) {
            final CollisionComponent collision = entity.getComponent(CollisionComponent.class);
            final TransformComponent transform = entity.getComponent(TransformComponent.class);

            if (collision != null && transform != null && collision.active) {
                collision.syncWithTransform(transform);

                Rectangle bounds = collision.bounds;
                int cellX = (int) Math.floor(bounds.x / CELL_SIZE);
                int cellY = (int) Math.floor(bounds.y / CELL_SIZE);
                long key = hash(cellX, cellY);

                spatialGrid.computeIfAbsent(key, k -> new ArrayList<>()).add(entity);
            }
        }

        for (Map.Entry<Long, List<Entity>> entry : spatialGrid.entrySet()) {
            int[] cell = unhash(entry.getKey());
            List<Entity> entities = entry.getValue();

            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    long neighborKey = hash(cell[0] + dx, cell[1] + dy);
                    List<Entity> neighborEntities = spatialGrid.get(neighborKey);

                    if (neighborEntities != null) {
                        for (Entity a : entities) {
                            CollisionComponent colA = a.getComponent(CollisionComponent.class);

                            if (colA.active) {
                                for (Entity b : neighborEntities) {
                                    if (a != b) {
                                        CollisionComponent colB = b.getComponent(CollisionComponent.class);

                                        if (colB.active && colA.bounds.overlaps(colB.bounds)) {
                                            this.bus.publish(new CollisionEvent(a, b));
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        ArrayList<Entity> toRemove = new ArrayList<>();
        for (Entity entity : snapshot) {
            if (entity.hasComponent(MeleeAttackComponent.class)) {
                toRemove.add(entity);
            }
        }

        for (Entity entity : toRemove) {
            this.bus.publish(new RemoveEntityEvent(entity));
            if (entity.hasComponent(TransformComponent.class)) {
                TransformComponent tc = entity.getComponent(TransformComponent.class);
                this.bus.publish(new RemoveEntityEventOnline(tc.identifier));
            }
        }
    }

    private long hash(int x, int y) {
        return (((long) x) << 32) ^ (y & 0xffffffffL);
    }

    private int[] unhash(long key) {
        int x = (int) (key >> 32);
        int y = (int) key;
        return new int[]{x, y};
    }
}
