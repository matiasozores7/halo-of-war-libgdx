package com.haloofwar.game.components;

import com.haloofwar.engine.Entity;
import com.haloofwar.interfaces.MovementController;

public class MovementComponent implements Component {
    public MovementController controller; 
    public float lastX, lastY;
    
    private float baseSpeed;
    private float currentSpeed; 
    private float speedDuration;   
    private float lastSpeed;
    private float lastDuration;   
    public final int MAX_SPEED = 300;
    

    public MovementComponent(MovementController controller, float speed) {
        this.controller = controller;
        this.lastX = 0;
        this.lastY = 0;
        this.baseSpeed = speed;
        this.currentSpeed = speed;
        this.speedDuration = 0f;
        this.lastSpeed = speed;
        this.lastDuration = 0f;
    }
    
    public void setTemporarySpeed(float newSpeed, float duration) {
        if (newSpeed > this.MAX_SPEED) {
        	newSpeed = this.MAX_SPEED;
        }
        
        this.currentSpeed = newSpeed;
        this.speedDuration = duration;
    }
    
    public void reduceDuration(float delta) {
        if (this.speedDuration > 0f) {
            this.speedDuration -= delta;
            if (this.speedDuration <= 0f) {
                this.speedDuration = 0f;
                this.currentSpeed = this.baseSpeed;
            }
        }
    }

    /** 🔍 Detecta si la velocidad o duración cambió desde el último frame */
    public boolean hasChanged() {
        boolean changed = (this.lastSpeed != this.currentSpeed) || (this.lastDuration != this.speedDuration);
        if (changed) {
            this.lastSpeed = this.currentSpeed;
            this.lastDuration = this.speedDuration;
        }
        return changed;
    }

    public float getCurrentSpeed() {
        return currentSpeed;
    }
    
    public float getBaseSpeed() {
        return baseSpeed;
    }
    
    public boolean isSpeedModified() {
        return speedDuration > 0f;
    }

    public void reset() {
        this.currentSpeed = baseSpeed;
        this.speedDuration = 0f;
        this.lastSpeed = baseSpeed;
        this.lastDuration = 0f;
    }

    public void changeTarget(Entity entity) {
        this.controller.changeTarget(entity);
    }
    
    public float getSpeedDuration() {
		return this.speedDuration;
	}
    
    public void dispose() {
        this.controller.dispose();
    }
}
