package com.haloofwar.game.systems;

import java.util.ArrayList;

import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.engine.events.RemoveEntityEvent;
import com.haloofwar.engine.events.online.RemoveEntityEventOnline;
import com.haloofwar.game.components.Component;
import com.haloofwar.game.components.TransformComponent;
import com.haloofwar.interfaces.Disposable;
import com.haloofwar.interfaces.Registrable;

/*
 * Aclaracion: No todos los sitemas es necesario que extiendan de esta pero
 * es una base para aquellos que necesiten manejar entidades con componentes 
 * en especifico
 * 
 * */

public abstract class EntitySystem implements Registrable, Disposable {

    protected final ArrayList<Entity> entities = new ArrayList<>();
    protected EventBus bus;
    
    public EntitySystem(EventBus bus) {
    	this.bus = bus;
    }
    
    @Override
    public void register(Entity e) {
        if (!this.entities.contains(e)) {
            this.entities.add(e);
        }
    }

    @Override
    public void unregister(Entity e) {
        this.entities.remove(e);
    }
    
    @Override
    public void unregisterByComponent(Class<? extends Component> component) {
        for(int i = this.entities.size() - 1; i >= 0; i--) {
        	if(this.entities.get(i).hasComponent(component)) {
        		
        		Entity entity = this.entities.remove(i);
        		this.bus.publish(new RemoveEntityEvent(entity));
        		
        		if(entity.hasComponent(TransformComponent.class)) {
        			TransformComponent tc = entity.getComponent(TransformComponent.class);
        			this.bus.publish(new RemoveEntityEventOnline(tc.identifier));
        		}
        	}
        }
    }
    
    @Override
    public void dispose() {
    	this.entities.clear();
    }
}
