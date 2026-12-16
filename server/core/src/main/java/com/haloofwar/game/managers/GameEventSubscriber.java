package com.haloofwar.game.managers;

import java.util.HashSet;
import java.util.Set;

import com.badlogic.gdx.math.Rectangle;
import com.haloofwar.common.context.GameContext;
import com.haloofwar.common.enumerators.GameState;
import com.haloofwar.common.enumerators.InventoryItemStatus;
import com.haloofwar.common.enumerators.LevelSceneType;
import com.haloofwar.common.enumerators.ObjectType;
import com.haloofwar.common.enumerators.PlayerType;
import com.haloofwar.common.managers.SceneManager;
import com.haloofwar.common.managers.TextureManager;
import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.ChangeSceneEvent;
import com.haloofwar.engine.events.CheckPlayersAliveEvent;
import com.haloofwar.engine.events.EndGameEvent;
import com.haloofwar.engine.events.EnterLevelEvent;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.engine.events.EventListenerManager;
import com.haloofwar.engine.events.FinishGameEvent;
import com.haloofwar.engine.events.GameStateEvent;
import com.haloofwar.engine.events.LevelCompletedEvent;
import com.haloofwar.engine.events.PeacefulEvent;
import com.haloofwar.engine.events.PlayMusicEvent;
import com.haloofwar.engine.events.PlayerDiedEvent;
import com.haloofwar.engine.events.RemoveEntitiesToChangeSceneEvent;
import com.haloofwar.engine.events.StopMusicEvent;
import com.haloofwar.engine.events.UnlockAchievementEvent;
import com.haloofwar.engine.events.UnlockLevelEvent;
import com.haloofwar.engine.events.UpdateInventoryEvent;
import com.haloofwar.engine.events.online.EnterLevelEventOnline;
import com.haloofwar.engine.events.online.FinishGameEventOnline;
import com.haloofwar.engine.events.online.GameOverEventOnline;
import com.haloofwar.engine.events.online.LevelCompletedEventOnline;
import com.haloofwar.engine.events.online.SwitchToSpectatorEventOnline;
import com.haloofwar.engine.events.online.UnlockAchievementEventOnline;
import com.haloofwar.engine.events.online.UpdateInventoryEventOnline;
import com.haloofwar.game.components.PlayerComponent;
import com.haloofwar.game.components.TransformComponent;
import com.haloofwar.game.cutscenes.LevelCompletedScene;
import com.haloofwar.game.cutscenes.LevelGameOverScene;
import com.haloofwar.game.factories.ObjectFactory;
import com.haloofwar.interfaces.Scene;
import com.haloofwar.network.GameController;
import com.haloofwar.ui.menus.ServerScreen;

public class GameEventSubscriber {
	private final EventListenerManager listenerManager = new EventListenerManager();
    private final EventBus bus;
    private final GameFlowManager flow;
    private final LevelCompletedScene completedScene;
    private final LevelGameOverScene gameOverScene;
    private final SceneManager sceneManager;
    private final TextureManager texture;
    private final Set<LevelSceneType> completedLevels;
    private final Set<LevelSceneType> lockedLevels;
    private final GameContext context;
    private final GameController controller;
    
    
    private TransformComponent kratosTransform;
    private TransformComponent masterchiefTransform;
    private int playersDeadCounter = 0;
    private Set<PlayerType> playersAlive;
    
    public GameEventSubscriber(
    	final GameFlowManager flow, 
    	final EventBus bus, 
    	final SceneManager sceneManager,
    	final Entity kratos, 
    	final Entity masterchief, 
    	final LevelCompletedScene completedScene,
    	final LevelGameOverScene gameOverScene,
    	final TextureManager texture,
    	final GameContext context,
    	final GameController controller
    ) {
        this.flow = flow;
        this.bus = bus;
        this.kratosTransform = kratos.getComponent(TransformComponent.class);
        this.masterchiefTransform = masterchief.getComponent(TransformComponent.class);
        
        this.completedScene = completedScene;
        this.gameOverScene = gameOverScene;
        this.sceneManager = sceneManager;

        this.completedLevels = new HashSet<LevelSceneType>();
        this.lockedLevels = LevelSceneType.getAllLockedLevels();
        this.subscribeEvents();
        
        this.texture = texture;
        this.playersAlive = PlayerType.getHash();
        this.context = context;
        this.controller = controller;
    }

    private void subscribeEvents() {
        this.listenerManager.add(this.bus, PlayerDiedEvent.class, this::onPlayerDied);
        this.listenerManager.add(this.bus, EnterLevelEvent.class, this::onEnterLevel);
        this.listenerManager.add(this.bus, LevelCompletedEvent.class, this::onLevelCompleted);
        this.listenerManager.add(this.bus, ChangeSceneEvent.class, this::onChangeScene);
        this.listenerManager.add(this.bus, GameStateEvent.class, this::onNewGameState);
        this.listenerManager.add(this.bus, UnlockLevelEvent.class, this::unlockLevel);
        this.listenerManager.add(this.bus, EndGameEvent.class, this::onEndGame);
        this.listenerManager.add(this.bus, FinishGameEvent.class, this::onFinishGame);
        this.bus.publish(new GameStateEvent(this.flow.getCurrentState()));
    }
    
    private void onNewGameState(GameStateEvent event) {
        this.flow.currentState = event.getState();
        
        if(event.getState().equals(GameState.GAME_OVER)) {
        	this.bus.publish(new GameOverEventOnline());
        }
    }
    
    private void onPlayerDied(PlayerDiedEvent event) {
    	final PlayerComponent pc = event.player.getComponent(PlayerComponent.class);
    	
    	if(!this.playersAlive.contains(pc.type)) {
    		return;
    	}
    	
    	this.playersDeadCounter++;
    	this.playersAlive.remove(pc.type);
    	
    	if(this.playersDeadCounter == 2) {
            this.bus.publish(new PeacefulEvent(!this.gameOverScene.isLevel()));
            this.flow.changeScene(this.gameOverScene);
    		this.bus.publish(new GameOverEventOnline());
    		this.resetCounters();
    		this.bus.publish(new RemoveEntitiesToChangeSceneEvent());
    	} else {
    		this.bus.publish(new SwitchToSpectatorEventOnline(pc.type));
    	}
    }
    
    private void resetCounters() {
    	this.playersDeadCounter = 0;
		this.playersAlive = PlayerType.getHash();
    }
    
    private void onEnterLevel(EnterLevelEvent event) { 
		if(this.lockedLevels.contains(event.type) || this.completedLevels.contains(event.type)) {
			return;
		}
		
		this.resetCounters();
		this.flow.lastPlayerXAtLobby = event.x;
		this.flow.lastPlayerYAtLobby = event.y;
        
    	this.bus.publish(new RemoveEntitiesToChangeSceneEvent());
        final Scene targetScene = this.sceneManager.get(event.type);
        targetScene.reset();
        
        this.bus.publish(new PeacefulEvent(!targetScene.isLevel()));
        
        
        if (targetScene != null) {
        	this.onChangeScene(new ChangeSceneEvent(event.type));
        }
        
        this.bus.publish(new EnterLevelEventOnline(event.type));
    }
    
    private void onLevelCompleted(LevelCompletedEvent event) {
    	if(event.getLevelType().getAchievementType() != null) {
    		this.bus.publish(new UnlockAchievementEvent(event.getLevelType().getAchievementType()));
    		this.bus.publish(new UnlockAchievementEventOnline(event.getLevelType().getAchievementType()));
    	}
    	
    	if (event.getLevelType() != null) {
    		this.completedLevels.add(event.getLevelType());
    	}
    	
        this.bus.publish(new StopMusicEvent());
        this.bus.publish(new PlayMusicEvent(this.completedScene.getMusic()));

    	this.bus.publish(new RemoveEntitiesToChangeSceneEvent());
        this.bus.publish(new PeacefulEvent(!this.completedScene.isLevel()));
        this.giveCoins(event.getLevelType());
        this.bus.publish(new LevelCompletedEventOnline(event.getLevelType()));
        
        if(this.lockedLevels.isEmpty()) {
  			this.finishGame();
          	
          }

        this.flow.changeScene(this.completedScene);
        
        this.playersDeadCounter = 0;

    }
    
    private void finishGame() {
		this.bus.publish(new FinishGameEvent());
	}
    
    private void onChangeScene(ChangeSceneEvent event) {
    	this.playersDeadCounter = 0;
        
    	this.bus.publish(new CheckPlayersAliveEvent());
        this.bus.publish(new PeacefulEvent(!event.getNextScene().isLevel()));
        
        final Scene nextScene = this.sceneManager.get(event.getNextScene());
        this.flow.changeScene(nextScene);
       
        this.bus.publish(new StopMusicEvent());
        this.bus.publish(new PlayMusicEvent(event.getNextScene().getScene().getMusic()));
    }
    
    private void unlockLevel(UnlockLevelEvent event) {
    	if(this.lockedLevels.contains(event.type)) {
    		this.lockedLevels.remove(event.type);
    	}
    }

    private void giveCoins(LevelSceneType type) {
        if (type == null) return;
        int coins = type.getGoldCoins();
        if (coins <= 0) return;

        if (this.playersAlive.contains(PlayerType.KRATOS)) {
            final Entity coinToKratos = ObjectFactory.createItem(new Rectangle(0,0,0,0), ObjectType.MONEDA_DE_ORO, this.texture);
            this.bus.publish(new UpdateInventoryEvent(this.kratosTransform.identifier, coinToKratos, coins, InventoryItemStatus.ADD));
            this.bus.publish(new UpdateInventoryEventOnline(this.kratosTransform.identifier, PlayerType.KRATOS, ObjectType.MONEDA_DE_ORO, coins, InventoryItemStatus.ADD));
        }

        if (this.playersAlive.contains(PlayerType.MASTER_CHIEF)) {
            final Entity coinToMasterchief = ObjectFactory.createItem(new Rectangle(0,0,0,0), ObjectType.MONEDA_DE_ORO, this.texture);
            this.bus.publish(new UpdateInventoryEvent(this.masterchiefTransform.identifier, coinToMasterchief, coins, InventoryItemStatus.ADD));
            this.bus.publish(new UpdateInventoryEventOnline(this.masterchiefTransform.identifier, PlayerType.MASTER_CHIEF, ObjectType.MONEDA_DE_ORO, coins, InventoryItemStatus.ADD));
        }
    }

    
    
    public void onFinishGame(FinishGameEvent event) {
    	this.context.getGameplay().getBus().publish(new FinishGameEventOnline());
    	this.dispose();
    	this.context.resetGameplay();
    	this.context.getGame().setScreen(new ServerScreen(this.context, this.controller));
	}
    
    public void onEndGame(EndGameEvent event) {
    	this.dispose();
    	this.context.resetGameplay();
    	this.context.getGame().setScreen(new ServerScreen(this.context, this.controller));

    }
    
    public Set<LevelSceneType> getCompletedLevels() {
        return this.completedLevels;
    }

	public void dispose() {
		this.listenerManager.clear();
	}
	
	public EventBus getBus() {
		return this.bus;
	}
}
