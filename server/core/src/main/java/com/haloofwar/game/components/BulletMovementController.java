package com.haloofwar.game.components;

import com.haloofwar.common.enumerators.Direction;
import com.haloofwar.engine.Entity;
import com.haloofwar.interfaces.MovementController;

public class BulletMovementController implements MovementController {

    private float dirX;
    private float dirY;
    private final float SPEED;
    private boolean active = true;
    private TransformComponent transform;

    public BulletMovementController(TransformComponent transform, final float DIR_X, final float DIR_Y, final float SPEED) {
        this.transform = transform;
        this.dirX = DIR_X;
        this.dirY = DIR_Y;
        this.SPEED = SPEED;
    }

    @Override
    public void update(float delta) {
        if (!this.active || this.transform == null) {
        	return;
        }

        this.transform.x += this.dirX * this.SPEED * delta;
        this.transform.y += this.dirY * this.SPEED * delta;
    }

    @Override
    public void changeTarget(final Entity entity) {
        if (entity != null && entity.hasComponent(TransformComponent.class)) {
            this.transform = entity.getComponent(TransformComponent.class);
        }
    }



    public void deactivate() {
        this.active = false;
    }

    public boolean isActive() {
        return this.active;
    }

    @Override
    public float getDirectionX() {
        return this.dirX;
    }

    @Override
    public float getDirectionY() {
        return this.dirY;
    }
    
	@Override
	public void setMove(boolean canMove) {
		
	}
	
	@Override
	public void setImmobility() {
		this.dirX = 0;
		this.dirY = 0;
	}
	
    @Override
    public void onUpdatePosition(Direction direction, boolean isPressed) {
        // las balas no reaccionan a eventos de dirección
    }

	@Override
	public void dispose() {
		// TODO Auto-generated method stub
		
	}
}
