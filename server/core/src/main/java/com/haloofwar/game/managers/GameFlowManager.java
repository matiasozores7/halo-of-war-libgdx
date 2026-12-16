package com.haloofwar.game.managers;

import com.haloofwar.common.context.GameplayContext;
import com.haloofwar.common.enumerators.GameState;
import com.haloofwar.common.managers.TextureManager;
import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.ResetStatsPlayerEvent;
import com.haloofwar.game.components.MovementComponent;
import com.haloofwar.game.components.TransformComponent;
import com.haloofwar.game.scenes.ExplorationScene;
import com.haloofwar.game.world.World;
import com.haloofwar.game.world.WorldCollisionInitializer;
import com.haloofwar.interfaces.Scene;

public class GameFlowManager {

    private Scene currentScene;
    public GameState currentState;
    private final GameplayContext gameplayContext;
    private final TextureManager texture;
    
    private Entity kratos;
    private Entity masterchief;

    public float lastPlayerXAtLobby = 4848f;
    public float lastPlayerYAtLobby = 2050f;
    
    public GameFlowManager(final TextureManager texture, final GameplayContext gameplayContext) {
    	this.gameplayContext = gameplayContext;
        this.kratos = this.gameplayContext.getKratos();
        this.masterchief = this.gameplayContext.getMasterchief();
        
        this.currentState = GameState.PLAYING;
        this.texture = texture;
    }

    public void update(float delta) {
        if (this.currentScene != null && (this.currentState.equals(GameState.PLAYING) || this.currentState.equals(GameState.WAITING))) {
            this.currentScene.update(delta);
        }
    }

    public void render(float delta) {
        if (this.currentScene != null) {
        	this.currentScene.render(delta);
        }
    }

    public void changeScene(Scene newScene) {
        if (this.currentScene != null) {
            this.currentScene.dispose();
            this.currentScene.hide();
        }
    	
        this.currentScene = newScene;
        if (this.currentScene != null) {
            this.currentScene.show();
            this.currentScene.reset();
            this.currentScene.reconfigureCamera();
            if (this.currentScene.getWorld() != null) {
            	WorldCollisionInitializer.initializeMapColliders(this.currentScene.getWorld().getMap(), this.texture, this.gameplayContext.getBus());
            	if(newScene instanceof ExplorationScene exploration) {
            		this.playerReposition(this.lastPlayerXAtLobby, this.lastPlayerYAtLobby);
            		exploration.respawn();
            	} else {
            		this.playerReposition(this.currentScene.getWorld());
            	}
            	
            	this.immobilize();
            	this.gameplayContext.getBus().publish(new ResetStatsPlayerEvent());
            }
        }

        this.currentState = GameState.PLAYING;
    }	

    public void playerReposition(final World world) {
        float x = world.getMap().getMetaData().getxSpawnPoint();
        float y = world.getMap().getMetaData().getySpawnPoint();
        
        TransformComponent tcKratos = this.kratos.getComponent(TransformComponent.class);
    	TransformComponent tcMasterchief = this.masterchief.getComponent(TransformComponent.class);
        
        tcKratos.x = x;
        tcKratos.y = y;
        
        tcMasterchief.x = x + 60; 
        tcMasterchief.y = y;
    }
    
    public void playerReposition(final float x, final float y) {
        TransformComponent tcKratos = this.kratos.getComponent(TransformComponent.class);
    	TransformComponent tcMasterchief = this.masterchief.getComponent(TransformComponent.class);
    	
    	tcKratos.x = x;
    	tcKratos.y = y;
		
		tcMasterchief.x = x + 60; 
		tcMasterchief.y = y;
	}
    
    private void immobilize() {
		MovementComponent mcKratos = this.kratos.getComponent(MovementComponent.class);
		mcKratos.controller.setImmobility();
		
		MovementComponent mcMasterchief = this.masterchief.getComponent(MovementComponent.class);
		mcMasterchief.controller.setImmobility();
    }

    public GameState getCurrentState() {
        return this.currentState;
    }
    
    public Scene getCurrentScene() {
		return this.currentScene;
	}
}
