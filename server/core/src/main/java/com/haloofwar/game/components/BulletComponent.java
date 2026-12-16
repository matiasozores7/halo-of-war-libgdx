package com.haloofwar.game.components;

import com.haloofwar.engine.Entity;

public class BulletComponent implements Component {
	public final Entity source;
    public final float DIR_X, DIR_Y;
    public final float SPEED;
    public final int DAMAGE;
    public boolean active = true;

    public BulletComponent(final Entity source, final float DIR_X, final float DIR_Y, final float SPEED, final int DAMAGE) {
        this.DIR_X = DIR_X;
        this.DIR_Y = DIR_Y;
        this.SPEED = SPEED;
        this.DAMAGE = DAMAGE;
        this.source = source;
    }
}
