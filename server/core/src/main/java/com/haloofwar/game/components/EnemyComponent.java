package com.haloofwar.game.components;

import com.haloofwar.common.enumerators.EnemyType;

public class EnemyComponent implements Component {
    public final EnemyType ENEMY_TYPE;
    public boolean hasDroppedItem = false;

    public EnemyComponent(EnemyType ENEMY_TYPE) {
        this.ENEMY_TYPE = ENEMY_TYPE;
    }
}
