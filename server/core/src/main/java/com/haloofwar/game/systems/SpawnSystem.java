package com.haloofwar.game.systems;

import com.badlogic.gdx.math.Vector2;
import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.engine.events.ResetEntitiesEvent;
import com.haloofwar.engine.events.SpawnEnemyEvent;
import com.haloofwar.engine.events.SpawnedEnemyEvent;
import com.haloofwar.engine.utils.RandomUtils;
import com.haloofwar.game.components.SpawnComponent;
import com.haloofwar.game.components.TransformComponent;

public class SpawnSystem extends EventEntitySystem {

	public SpawnSystem(EventBus bus) {
		super(bus);
		this.listenerManager.add(bus, SpawnEnemyEvent.class, this::onSpawnEnemy);
		this.listenerManager.add(bus, ResetEntitiesEvent.class, this::resetEntities);
	}
	
	@Override
	public void register(Entity entity) {
		if(entity.hasComponent(SpawnComponent.class) && entity.hasComponent(TransformComponent.class)) {
			super.register(entity);
		}
	}
	
	private void onSpawnEnemy(SpawnEnemyEvent event) {
		Vector2 position = this.generateCoords();
		this.bus.publish(new SpawnedEnemyEvent(event.type, position.x, position.y));
	}	
	
	public Vector2 generateCoords() {
		final Entity entity = this.generateEntity();
		
		final TransformComponent tc = entity.getComponent(TransformComponent.class);
		final float X = tc.x + RandomUtils.generateFloat(tc.width + 1);
		final float Y = tc.y + RandomUtils.generateFloat(tc.height + 1);
		
		return new Vector2(X, Y);
	}
	
	private Entity generateEntity() {
		final int INDEX = RandomUtils.generateInt(this.entities.size());
		return this.entities.get(INDEX);
	}
	
	public void resetEntities(ResetEntitiesEvent event) {
		this.entities.clear();
	}
}
