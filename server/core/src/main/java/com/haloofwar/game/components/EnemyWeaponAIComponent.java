package com.haloofwar.game.components;

import com.badlogic.gdx.math.MathUtils;

public class EnemyWeaponAIComponent implements Component {
    public float shootTimer;
    public final float SHOOT_INTERVAL;

    public EnemyWeaponAIComponent(final float MIN_SHOOT_INTERVAL, final float MAX_SHOOT_INTERVAL) {
        this.shootTimer = MathUtils.random(0f, MAX_SHOOT_INTERVAL);
        this.SHOOT_INTERVAL = MathUtils.random(MIN_SHOOT_INTERVAL, MAX_SHOOT_INTERVAL);
    }
}