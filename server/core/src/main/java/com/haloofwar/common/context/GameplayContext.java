package com.haloofwar.common.context;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.haloofwar.common.enumerators.PlayerType;
import com.haloofwar.common.managers.TextureManager;
import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.ChangeTargetEvent;
import com.haloofwar.engine.events.CheckPlayersAliveEvent;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.engine.events.EventListenerManager;
import com.haloofwar.engine.events.NewEntityEvent;
import com.haloofwar.engine.events.PlayerDiedEvent;
import com.haloofwar.engine.events.RemoveEntitiesToChangeSceneEvent;
import com.haloofwar.engine.events.RemoveEntityEvent;
import com.haloofwar.engine.events.RespawnPlayerEventOnline;
import com.haloofwar.engine.events.SwitchTargetByTimerEvent;
import com.haloofwar.engine.events.online.SwitchToSpectatorEventOnline;
import com.haloofwar.game.components.BulletComponent;
import com.haloofwar.game.components.CollectComponent;
import com.haloofwar.game.components.EnemyComponent;
import com.haloofwar.game.components.HealthComponent;
import com.haloofwar.game.components.PlayerComponent;
import com.haloofwar.game.components.PowerUpComponent;
import com.haloofwar.game.components.SpawnComponent;
import com.haloofwar.game.components.StockComponent;
import com.haloofwar.game.components.VillagerComponent;
import com.haloofwar.game.components.WallComponent;
import com.haloofwar.game.factories.SystemFactory;
import com.haloofwar.game.systems.SystemCollection;
import com.haloofwar.interfaces.Disposable;
import com.haloofwar.interfaces.Renderable;
import com.haloofwar.interfaces.Updatable;

public class GameplayContext {
    private SystemCollection systems;
    private final EventListenerManager listenerManager = new EventListenerManager();
    
    private Entity currentPlayer;
    private Entity kratos;
    private Entity masterchief;
    
    private final EventBus gameplayBus;
    private final SpriteBatch batch;
    private final TextureManager texture;
    
    public GameplayContext(final SpriteBatch batch, final TextureManager texture, final EventBus gameplayBus) {
        this.gameplayBus = gameplayBus;
        this.batch = batch;
        this.texture = texture;
        this.initializeEvents();
        this.systems = SystemFactory.createGameplaySystems(this.batch, this.texture, this.gameplayBus, this);
    }

    private void initializeEvents() {
    	if(this.gameplayBus == null) {
    		System.out.println("No se pueden inicializar los eventos porque el GameplayBus es nulo... | GameplayContext");
            return;
    	}
    	
        this.listenerManager.add(this.gameplayBus, NewEntityEvent.class, this::addEntity);
        this.listenerManager.add(this.gameplayBus, RemoveEntityEvent.class, this::removeEntity);
        this.listenerManager.add(this.gameplayBus, RemoveEntitiesToChangeSceneEvent.class, this::removeEntitiesForChangeScene);
        this.listenerManager.add(this.gameplayBus, CheckPlayersAliveEvent.class, this::checkPlayers);
        this.listenerManager.add(this.gameplayBus, SwitchToSpectatorEventOnline.class, this::switchTarget);
        this.listenerManager.add(this.gameplayBus, SwitchTargetByTimerEvent.class, this::switchTargetByTimer);
    }
    
    public void addEntity(final NewEntityEvent event) {
        this.systems.addEntity(event.entity);
    }

    public void removeEntity(final RemoveEntityEvent event) {
    	
    	if(event.entity.hasComponent(PlayerComponent.class)) {
    		PlayerComponent pc = event.entity.getComponent(PlayerComponent.class);
    		System.out.println("Intento de remover jugador: " + pc.type);
    		
    		this.gameplayBus.publish(new PlayerDiedEvent(event.entity));
    	}
    	
        this.systems.removeEntity(event.entity);
    }
    
    private void removeEntitiesForChangeScene(final RemoveEntitiesToChangeSceneEvent event) {
    	this.systems.removeEntityByComponent(EnemyComponent.class);
    	this.systems.removeEntityByComponent(WallComponent.class);
    	this.systems.removeEntityByComponent(CollectComponent.class);
    	this.systems.removeEntityByComponent(PowerUpComponent.class);
    	this.systems.removeEntityByComponent(SpawnComponent.class);
    	this.systems.removeEntityByComponent(StockComponent.class);
    	this.systems.removeEntityByComponent(VillagerComponent.class);
    	this.systems.removeEntityByComponent(BulletComponent.class);
    }
    
    private void checkPlayers(final CheckPlayersAliveEvent event) {
    	this.checkPlayer(this.kratos);
    	this.checkPlayer(this.masterchief);
    }
    
    private void checkPlayer(final Entity entity) {
    	if(!entity.hasComponent(PlayerComponent.class)) {
    		System.out.println("No es un jugador, no se puede validar la existencia... | GameplayContext");
    		return;
    	}
    	
    	final HealthComponent hc = entity.getComponent(HealthComponent.class);
    	
    	if(hc.reset()) {
    		PlayerComponent pc = entity.getComponent(PlayerComponent.class);
    		this.gameplayBus.publish(new NewEntityEvent(entity));
    		this.gameplayBus.publish(new RespawnPlayerEventOnline(pc.type));
    	}
    }
    
    // SE DUPLICA LISTENER DE SWITCH (ServerGameController lo usa) ACA ESTE PODRIA ESTAR ELIMINADO
    private void switchTarget(final SwitchToSpectatorEventOnline event) {
    	final Entity newTarget;
    	
    	if(event.type.equals(PlayerType.KRATOS)) {
    		newTarget = this.masterchief;
    	} else {
    		newTarget = this.kratos;
    	}
    	
    	this.gameplayBus.publish(new ChangeTargetEvent(newTarget));
    }
    
    private void switchTargetByTimer(SwitchTargetByTimerEvent event) {
    	if(!this.playerIsAlive(PlayerType.KRATOS) || !this.playerIsAlive(PlayerType.MASTER_CHIEF)) {
			return;
    	}
    	
    	final Entity newTarget = this.getPlayerByType(PlayerType.generate());
    	this.gameplayBus.publish(new ChangeTargetEvent(newTarget));
    }


    public void initializePlayer(final Entity player) {
    	if(player == null) {
    		System.out.println("No se ha podido inicializar al jugador porque es nulo... | GameplayContext");
    		return;
    	}
    	
        if (player.hasComponent(PlayerComponent.class)) {
        	if(this.currentPlayer == null) {
        		this.currentPlayer = player;
        	}
        	
        	this.addEntity(new NewEntityEvent(player));
        	
        	final PlayerType TYPE = player.getComponent(PlayerComponent.class).type;
        	
        	if(TYPE.equals(PlayerType.KRATOS)) {
        		this.kratos = player;
        	} else {
        		this.masterchief = player;
        	}
        }
    }
    
    public Entity getPlayerByType(final PlayerType TYPE) {
    	Entity entityFound = null;
    	
		if(TYPE == null) {
			System.out.println("No se ha podido obtener al jugador porque el tipo es nulo... | GameplayContext");
			return entityFound;
		}
		
		if(TYPE.equals(PlayerType.KRATOS)) {
			if(this.kratos == null) {
				System.out.println("No se ha podido obtener a Kratos porque es nulo... | GameplayContext");
			} else {
				entityFound = this.kratos;
			}
		} else if(TYPE.equals(PlayerType.MASTER_CHIEF)) {
			if(this.masterchief == null) {
				System.out.println("No se ha podido obtener a Master Chief porque es nulo... | GameplayContext");
			} else {
				entityFound = this.masterchief;
			}
		} else {
			System.out.println("No se ha podido obtener al jugador porque el tipo es inválido... | GameplayContext");
		}
    	
		return entityFound;
    }
    
    public Entity generateTarget() {
    	if(!this.playerIsAlive(PlayerType.KRATOS) && !this.playerIsAlive(PlayerType.MASTER_CHIEF)) {
    		System.out.println("Ningún jugador está vivo, no se puede generar un target... | GameplayContext");
    		return null;
    	} else if(this.playerIsAlive(PlayerType.KRATOS) && !this.playerIsAlive(PlayerType.MASTER_CHIEF)) {
    		return this.kratos;
    	} else if(!this.playerIsAlive(PlayerType.KRATOS) && this.playerIsAlive(PlayerType.MASTER_CHIEF)) {
    		return this.masterchief;
    	} else {
    		return this.getPlayerByType(PlayerType.generate());
    	}
    }
    
    private boolean playerIsAlive(PlayerType type) {
    	final Entity entity = this.getPlayerByType(type);
    	final HealthComponent hc = entity.getComponent(HealthComponent.class);
    	
    	return hc.alive;
    }
    
    public void initializePlayers(final Entity player1, final Entity player2) {
    	this.initializePlayer(player1);
    	this.initializePlayer(player2);
    }

    public void update(float delta) {
        for (Updatable system : this.systems.getUpdateSystems()) {
            system.update(delta);
        }
    }

    public void render() {
        for (Renderable system : this.systems.getRenderSystems()) {
            system.render();
        }
    }

    public Entity getCurrentPlayer() {
        return this.currentPlayer;
    }
    
    public Entity getKratos() {
		return this.kratos;
	}
    
    public Entity getMasterchief() {
		return this.masterchief;
	}

    public EventBus getBus() {
        return this.gameplayBus;
    }
    
    public void reset() {
        if (this.gameplayBus != null) {
            this.systems = SystemFactory.createGameplaySystems(this.batch, this.texture, this.gameplayBus, this);
            this.initializeEvents();
        }
    }
    
    public void dispose() {
    	this.listenerManager.clear();
    	
    	if(this.systems != null) {
    		for (Disposable system : this.systems.getDisposableSystems()) {
                system.dispose();
            }
    	}
        
    	
        this.currentPlayer = null;
        this.kratos = null;
        this.masterchief = null;
    }
}
