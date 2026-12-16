package com.haloofwar.game.factories;

import com.haloofwar.common.context.GameContext;
import com.haloofwar.common.context.GameplayContext;
import com.haloofwar.common.enumerators.EnemyType;
import com.haloofwar.engine.Entity;
import com.haloofwar.game.components.TargetComponent;
import com.haloofwar.game.components.TransformComponent;
import com.haloofwar.game.components.VisibilityComponent;
import com.haloofwar.game.config.ComponentPresets;

public final class EnemyFactory {
    private final GameplayContext gameplay;
    
    public EnemyFactory(final GameContext context) {
        this.gameplay = context.getGameplay();
    }

    public Entity create(final int IDENTIFIER, final EnemyType TYPE, final float X, final float Y) {
        if(this.gameplay.getCurrentPlayer() == null) {
        	System.out.println("No se puede crear al enemigo, el jugador es nulo y no tiene trackeo... | EnemyFactory");
        	return null;
        }
    	
        final Entity player = this.gameplay.generateTarget();
        
        if(player == null) {
        	System.out.println("Ha ocurrido un error al intentar generar a un enemigo, no existe un target disponible...");
        }
        
    	final Entity entity = new Entity();
        TransformComponent transform = ComponentPresets.createTransform(IDENTIFIER, X, Y, TYPE.getWidth(), TYPE.getHeight());
        entity.addComponent(transform);
        entity.addComponent(ComponentPresets.createHealth(TYPE.getHealth()));
        entity.addComponent(ComponentPresets.createCollision(X, Y, TYPE.getWidth(), TYPE.getHeight()));
        entity.addComponent(ComponentPresets.createName(TYPE));
        entity.addComponent(ComponentPresets.createEnemy(TYPE));
        entity.addComponent(ComponentPresets.createObstacle());
        entity.addComponent(ComponentPresets.createEnemyMovement(transform, player.getComponent(TransformComponent.class), player.getComponent(VisibilityComponent.class)));
        
        if(TYPE.getWeapon() != null) {
        	 entity.addComponent(ComponentPresets.createEquipment(TYPE.getWeapon()));
             entity.addComponent(ComponentPresets.createEnemyWeaponAI(TYPE.getMinShootTimer(), TYPE.getMaxShootTimer()));
        }
       
        entity.addComponent(new TargetComponent(player.getComponent(TransformComponent.class))); 
        
        return entity;
    }

}