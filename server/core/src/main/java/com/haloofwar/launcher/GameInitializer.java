package com.haloofwar.launcher;

import com.haloofwar.common.context.GameContext;
import com.haloofwar.common.context.GameplayContext;
import com.haloofwar.common.enumerators.Background;
import com.haloofwar.common.enumerators.SceneType;
import com.haloofwar.engine.Entity;
import com.haloofwar.game.cutscenes.LevelCompletedScene;
import com.haloofwar.game.cutscenes.LevelGameOverScene;
import com.haloofwar.game.managers.GameEventSubscriber;
import com.haloofwar.game.managers.GameFlowManager;
import com.haloofwar.game.managers.GameManager;
import com.haloofwar.network.GameController;

public class GameInitializer {
	
	public static void initializeGameplay(final GameContext context, final Entity player1, final Entity player2, final GameController controller) {
    	final GameplayContext gameplay = context.getGameplay();
    	gameplay.initializePlayers(player1, player2);

    	final GameManager manager = initializeLocalGameManager(context, controller);
    	context.getGame().setScreen(manager);
    }
    
    private static GameManager initializeLocalGameManager(final GameContext context, final GameController controller) {
    	final GameFlowManager flow = new GameFlowManager(context.getTexture(), context.getGameplay());
    	
    	final LevelCompletedScene completedScene = new LevelCompletedScene(
    			context.getStaticCamera(),
                context.getRender().getBatch(),
                context.getTexture().get(Background.VICTORY),
                context.getGameplay().getBus(),
                SceneType.MAIN
        );
    	
    	final LevelGameOverScene gameOverScene = new LevelGameOverScene(
    			context.getStaticCamera(),
                context.getRender().getBatch(),
                context.getTexture().get(Background.GAME_OVER),
                context.getGameplay().getBus(),
                SceneType.MAIN
        );
    	
    	final GameEventSubscriber subscriber = new GameEventSubscriber(
                flow,
                context.getGameplay().getBus(),
                context.getScene(),
                context.getGameplay().getKratos(),
                context.getGameplay().getMasterchief(),
                completedScene,
                gameOverScene,
                context.getTexture(),
                context,
                controller
        );
    	
    	return new GameManager(flow, subscriber);
    }
}
