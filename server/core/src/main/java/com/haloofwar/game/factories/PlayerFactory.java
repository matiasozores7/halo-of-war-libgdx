package com.haloofwar.game.factories;

import com.haloofwar.common.context.GameContext;
import com.haloofwar.common.enumerators.PlayerType;
import com.haloofwar.common.managers.TextureManager;
import com.haloofwar.engine.Entity;
import com.haloofwar.engine.cameras.GameWorldCamera;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.game.config.ComponentPresets;

public final class PlayerFactory {

    private final TextureManager texture;
    private final EventBus gameplayBus;
    private final GameWorldCamera worldCamera;
    
    
    public PlayerFactory(final GameContext context) {
        this.texture = context.getTexture();
        this.gameplayBus = context.getGameplay().getBus();
        this.worldCamera = context.getWorldCamera();
    }

    public Entity create(final int IDENTIFIER, final PlayerType TYPE, final float X, final float Y) {   
    	final Entity entity = new Entity();
    	entity.addComponent(ComponentPresets.createTransform(IDENTIFIER, X, Y));
    	entity.addComponent(ComponentPresets.createObstacle());
		entity.addComponent(ComponentPresets.createHealth());
		entity.addComponent(ComponentPresets.createCollision(X, Y));
		entity.addComponent(ComponentPresets.createPlayerMovement(this.gameplayBus));
		entity.addComponent(ComponentPresets.createCrosshair(TYPE, this.texture, this.worldCamera));
		entity.addComponent(ComponentPresets.createName(TYPE));
		entity.addComponent(ComponentPresets.createInventory());
		entity.addComponent(ComponentPresets.createEquipment(TYPE.getWeapon()));
		entity.addComponent(ComponentPresets.createPlayer(TYPE));
		entity.addComponent(ComponentPresets.createVisibility());
		entity.addComponent(ComponentPresets.createEquipment(TYPE.getWeapon()));
		entity.addComponent(ComponentPresets.createAchievements());
		entity.addComponent(ComponentPresets.createVestment(TYPE));

		return entity;
    }

    public Entity create(final int IDENTIFIER, final PlayerType TYPE) {
    	return this.create(IDENTIFIER, TYPE, 0, 0);
    }
}
