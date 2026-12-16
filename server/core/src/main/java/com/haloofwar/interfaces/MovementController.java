package com.haloofwar.interfaces;

import com.haloofwar.common.enumerators.Direction;
import com.haloofwar.engine.Entity;

public interface MovementController extends Disposable {
	float getDirectionX();
	float getDirectionY(); 
	void setImmobility();

	default void update(float delta) {}
	void changeTarget(Entity entity);
	void onUpdatePosition(Direction direction, boolean isPressed);
	void setMove(boolean canMove);
}
