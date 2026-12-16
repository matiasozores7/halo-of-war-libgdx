package com.haloofwar.interfaces;

import com.haloofwar.engine.Entity;
import com.haloofwar.game.components.Component;

public interface Registrable {
    void register(Entity entity);
    void unregister(Entity entity);
    void unregisterByComponent(Class<? extends Component> component);
}
