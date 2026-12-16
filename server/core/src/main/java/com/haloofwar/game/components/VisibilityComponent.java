package com.haloofwar.game.components;

public class VisibilityComponent implements Component {
    private boolean isVisible = true;
    private float invisibleDuration = 0f;

    public void setInvisible(float duration) {
        this.invisibleDuration = duration;
        this.isVisible = duration <= 0f;
    }

    public void reduceDuration(float delta) {
        if (this.invisibleDuration > 0f) {
            this.invisibleDuration -= delta;
            if (this.invisibleDuration <= 0f) {
                this.invisibleDuration = 0f;
                this.isVisible = true;
            }
        }
    }

    public boolean isVisible() {
        return this.isVisible;
    }

    public float getInvisibleDuration() {
        return this.invisibleDuration;
    }
    
    public void reset() {
    	this.isVisible = true;
    	this.invisibleDuration = 0f;
    }
}
