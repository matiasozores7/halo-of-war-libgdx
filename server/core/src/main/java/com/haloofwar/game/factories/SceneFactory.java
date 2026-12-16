package com.haloofwar.game.factories;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.haloofwar.common.context.GameContext;
import com.haloofwar.common.context.GameplayContext;
import com.haloofwar.engine.cameras.GameWorldCamera;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.game.dependences.LevelData;
import com.haloofwar.game.managers.LevelController;
import com.haloofwar.game.scenes.ExplorationScene;
import com.haloofwar.game.scenes.GameScene;
import com.haloofwar.game.scenes.Level;
import com.haloofwar.game.world.MapRenderer;
import com.haloofwar.game.world.NPCSpawner;
import com.haloofwar.game.world.World;
import com.haloofwar.game.world.WorldContext;
import com.haloofwar.interfaces.SceneDescriptor;
import com.haloofwar.ui.HUD;

public final class SceneFactory {
	private final HUDFactory hudFactory;
	private final NPCFactory npcFactory;
	private final CutSceneFactory cutsceneFactory;
	private final EventBus gameplayBus;
	private final GameplayContext gameplay;
	private final SpriteBatch batch;
	private final GameWorldCamera worldCamera;
	private final EnemyFactory enemyFactory;
	
	public SceneFactory(final GameContext context, final HUDFactory hudFactory, final NPCFactory npcFactory, final CutSceneFactory cutsceneFactory, final EnemyFactory enemyFactory) {
		this.hudFactory = hudFactory;
		this.npcFactory = npcFactory;
		this.cutsceneFactory = cutsceneFactory;
		this.gameplayBus = context.getGameplay().getBus();
		this.gameplay = context.getGameplay();
		this.batch = context.getRender().getBatch();
		this.worldCamera = context.getWorldCamera();
		this.enemyFactory = enemyFactory;
	}
	
    public GameScene create(final SceneDescriptor DESCRIPTOR) {
        final World world = this.build(DESCRIPTOR);
        final HUD hud;

        if (DESCRIPTOR.isLevel()) {
        	final LevelData data = DESCRIPTOR.getLevelData();
        	hud = this.hudFactory.createLevelHUD(data);
        	
            final LevelController controller = new LevelController(
                data,
                this.gameplayBus,
                hud,
                this.cutsceneFactory.create(DESCRIPTOR.getCutSceneType(), DESCRIPTOR.getMusic()),
                enemyFactory
            );
            
            final Level level = new Level(DESCRIPTOR, world, hud, controller);
            return level;
            
        } else {
        	hud = this.hudFactory.createLobbyHUD();
        	final TiledMap map = world.getTiled();
        	final NPCSpawner npcSpawner = new NPCSpawner(this.npcFactory, this.gameplayBus, map);
        	
            return new ExplorationScene(DESCRIPTOR, world, hud, npcSpawner);
        }
    }


	private World build(final SceneDescriptor DESCRIPTOR) {
		final MapRenderer map = new MapRenderer(DESCRIPTOR);
		WorldContext worldContext = new WorldContext(map, this.gameplay, this.batch, this.worldCamera);
		return new World(map, worldContext);
	}
}
