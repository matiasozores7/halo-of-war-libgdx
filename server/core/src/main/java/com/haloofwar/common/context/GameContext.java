package com.haloofwar.common.context;

import com.haloofwar.common.managers.RenderManager;
import com.haloofwar.common.managers.SceneManager;
import com.haloofwar.common.managers.TextureManager;
import com.haloofwar.engine.cameras.GameStaticCamera;
import com.haloofwar.engine.cameras.GameWorldCamera;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.game.config.FactoryCollection;
import com.haloofwar.launcher.HaloOfWarPrincipal;

public class GameContext {
    private final HaloOfWarPrincipal game;

    private final TextureManager texture;
    private final RenderManager render;

    private final GameStaticCamera staticCamera;
    private final GameWorldCamera worldCamera;

    private GameplayContext gameplay;
    private FactoryCollection factories;
    private SceneManager sceneManager;

    private final EventBus globalBus;
    private final EventBus gameplayBus;

    public GameContext(final HaloOfWarPrincipal game) {
        this.game = game;

        this.texture = new TextureManager();
        this.render = new RenderManager();

        this.globalBus = new EventBus();
        this.gameplayBus = new EventBus();
        
        this.staticCamera = new GameStaticCamera();
        this.worldCamera = new GameWorldCamera();
    }
    
    public void createGameplay() {
        this.gameplay = new GameplayContext(this.render.getBatch(), this.texture, this.gameplayBus);
        this.factories = new FactoryCollection(this);
        this.sceneManager = new SceneManager(this.factories.getSceneFactory());
    }

    public HaloOfWarPrincipal getGame() {
        return this.game;
    }

    public TextureManager getTexture() {
        return this.texture;
    }
    
    public RenderManager getRender() {
        return this.render;
    }

    public GameStaticCamera getStaticCamera() {
        return this.staticCamera;
    }

    public GameWorldCamera getWorldCamera() {
        return this.worldCamera;
    }

    public GameplayContext getGameplay() {
        return this.gameplay;
    }

    public FactoryCollection getFactories() {
        return this.factories;
    }

    public SceneManager getScene() {
        return this.sceneManager;
    }

    public EventBus getGlobalBus() {
        return this.globalBus;
    }
    
    public EventBus getGameplayBus() {
		return this.gameplayBus;
	}

    public void resetGameplay() {
    	if(this.sceneManager != null) {
        	this.sceneManager.clear();
    	}
    	
        if (this.gameplay != null) {
            this.gameplay.dispose(); 
        }
    }
    
    public void dispose() {
        this.gameplayBus.clear();
        this.globalBus.clear();
        this.render.dispose();
        this.texture.dispose();
    }
}
