package com.haloofwar.game.managers;

import com.haloofwar.common.enumerators.EnemyType;
import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.*;
import com.haloofwar.engine.events.online.*;
import com.haloofwar.engine.utils.RandomUtils;
import com.haloofwar.game.components.EnemyComponent;
import com.haloofwar.game.components.TransformComponent;
import com.haloofwar.game.cutscenes.CutScene;
import com.haloofwar.game.dependences.LevelData;
import com.haloofwar.game.factories.EnemyFactory;
import com.haloofwar.ui.HUD;

public class LevelController {

    private final LevelData data;
    private final EventBus gameplayBus;
    private final EventListenerManager listenerManager = new EventListenerManager();
    private final HUD hud;
    private final CutScene cutscene;
    private final EnemyFactory enemyFactory;

    private boolean levelCompleted = false;
    private boolean waitingStart = true;
    private boolean waitingEnd = false;
    private boolean countdownStarted = false;
    private boolean countdownActive = false;
    private boolean nextWavePending = false;
    private boolean initialSpawnDone = false;

    private float waitTimer = 0f;
    private float spawnTimer = 0f;
    private float switchTargetTimer = 0f;
    private float countdownTimer = 0f;
    private float nextWaveDelayTimer = 0f;

    private static final float WAIT_DURATION = 5f;
    private static final float SWITCH_INTERVAL = 5f;

    private int countdownStep = 0;
    private int currentAliveEnemies = 0;
    
    public LevelController(LevelData data, EventBus gameplayBus, HUD hud, CutScene cutscene, EnemyFactory enemyFactory) {
        this.data = data;
        this.gameplayBus = gameplayBus;
        this.hud = hud;
        this.cutscene = cutscene;
        this.enemyFactory = enemyFactory;
    }

    private void subscribeEvents() {
        this.listenerManager.add(this.gameplayBus, RemoveEntityEvent.class, this::updateEnemiesDefeated);
        this.listenerManager.add(this.gameplayBus, SpawnedEnemyEvent.class, this::onSpawnedEnemy);
        if(this.cutscene != null) {
    		this.listenerManager.add(this.gameplayBus, NextEvent.class, this.cutscene::onNext);
        }
    }

    private void onSpawnedEnemy(SpawnedEnemyEvent event) {
        if (this.levelCompleted || this.waitingEnd) {
        	return;
        }
        
    	final Entity enemy = this.enemyFactory.create(RandomUtils.generateUniqueId(), event.type, event.x, event.y);
        this.gameplayBus.publish(new NewEntityEvent(enemy));

        final EnemyComponent ec = enemy.getComponent(EnemyComponent.class);
        final TransformComponent tc = enemy.getComponent(TransformComponent.class);
        this.gameplayBus.publish(new SpawnEnemyEventOnline(tc.identifier, ec.ENEMY_TYPE, tc.x, tc.y));

        this.currentAliveEnemies++;
    }

    public void update(float delta) {
        if (this.cutscene != null && !this.cutscene.isFinished()) {
            this.cutscene.update(delta);
            return;
        }

        this.updateCountdown(delta);
        this.updateNextWaveDelay(delta);

        if (this.waitingStart) {
            handleWaitingStart(delta);
            return;
        }

        if (this.waitingEnd) {
            this.waitTimer += delta;
            if (this.waitTimer >= 3f) {
                this.waitingEnd = false;
                this.endLevelNow();
            }
            return;
        }

        if (!this.initialSpawnDone) {
            this.initialWait(delta);
        } else if (!this.levelCompleted) {
            this.handleSpawning(delta);
            this.checkLevelCompletion();
        }

        this.switchTargetTimer += delta;
        if (this.switchTargetTimer >= SWITCH_INTERVAL) {
            this.switchTargetTimer = 0f;
            this.gameplayBus.publish(new SwitchTargetByTimerEvent());
        }
    }

    private void handleWaitingStart(float delta) {
        this.waitTimer += delta;

        if (!this.countdownStarted && this.waitTimer >= 1f) {
            this.countdownStarted = true;
            this.startCountdown();
        }

        if (this.waitTimer >= WAIT_DURATION) {
            this.waitingStart = false;
            this.waitTimer = 0f;
            this.initialSpawnDone = false;
            this.spawnTimer = 0f;
        }
    }

    private void startCountdown() {
        this.countdownActive = true;
        this.countdownTimer = 0f;
        this.countdownStep = 0;
        this.gameplayBus.publish(new ShowTextEventOnline("La batalla comienza en 3", 1));
    }

    private void updateCountdown(float delta) {
        if (!countdownActive) return;
        countdownTimer += delta;

        if (countdownStep == 0 && countdownTimer >= 1f) {
            countdownStep++;
            this.gameplayBus.publish(new ShowTextEventOnline("La batalla comienza en 2", 1));
        } else if (countdownStep == 1 && countdownTimer >= 2f) {
            countdownStep++;
            this.gameplayBus.publish(new ShowTextEventOnline("La batalla comienza en 1", 1));
        } else if (countdownStep == 2 && countdownTimer >= 3f) {
            countdownStep++;
            this.gameplayBus.publish(new ShowTextEventOnline(this.data.getLevelSceneType().getScene().getName() + " AQUI VAMOS", 1));
            countdownActive = false;
        }
    }

    private void updateNextWaveDelay(float delta) {
        if (!nextWavePending) return;
        nextWaveDelayTimer += delta;
        if (nextWaveDelayTimer >= 1f) {
            nextWavePending = false;
            this.data.incrementWave();
            this.gameplayBus.publish(new UpdateLevelDataEventOnline(this.data.getEnemiesDefeated(), this.data.getWavesPassed()));
            this.spawnTimer = 0f;
        }
    }

    private void initialWait(float delta) {
    	this.initialSpawnDone = true; 
    }

    private void handleSpawning(float delta) {
        this.spawnTimer += delta;
        if (this.spawnTimer >= this.data.getEnemySpawnRate()) {
            this.spawnTimer = 0f;

            int enemiesDefeated = this.data.getEnemiesDefeated();
            int enemiesPerWave = this.data.getEnemiesToDefeatPerWave();
            int enemiesThisWave = enemiesDefeated % enemiesPerWave;

            if (this.currentAliveEnemies < this.data.getMaxEnemies()
            	    && enemiesThisWave < enemiesPerWave
            	    && this.data.getEnemiesDefeated() < this.data.getEnemiesToDefeat()) {
                EnemyType enemyType = EnemyType.getEnemyByCollection(this.data.getLevelSceneType().getEnemies());
                this.gameplayBus.publish(new SpawnEnemyEvent(enemyType));
            }
        }
    }

    private void updateEnemiesDefeated(final RemoveEntityEvent event) {
        if (event.entity.hasComponent(EnemyComponent.class)) {
            this.currentAliveEnemies = Math.max(0, this.currentAliveEnemies - 1);
            this.data.incrementEnemiesDefeated();
            this.gameplayBus.publish(new UpdateLevelDataEventOnline(this.data.getEnemiesDefeated(), this.data.getWavesPassed()));

            int enemiesDefeated = this.data.getEnemiesDefeated();
            int enemiesPerWave = this.data.getEnemiesToDefeatPerWave();

            if (enemiesDefeated % enemiesPerWave == 0 && enemiesDefeated < this.data.getEnemiesToDefeat()) {
                this.gameplayBus.publish(new ShowTextEventOnline(
                        "¡Oleada " + (this.data.getWavesPassed() + 1) + "/" + this.data.getWaveCount() + " completada!", 1));
                this.triggerNextWaveDelay();
            }
        }
    }

    private void triggerNextWaveDelay() {
        this.nextWaveDelayTimer = 0f;
        this.nextWavePending = true;
    }

    private void checkLevelCompletion() {
        if (this.data.getLevelSceneType() == null) return;

        if (this.data.allEnemiesDefeated()) {
            this.levelCompleted = true;
            this.gameplayBus.publish(new ShowTextEventOnline("¡Han sobrevivido a la batalla!", 3));
            this.gameplayBus.publish(new ResetEntitiesEvent());
            this.waitingEnd = true;
            this.waitTimer = 0f;
        }
    }

    private void endLevelNow() {
        this.gameplayBus.publish(new LevelCompletedEvent(data.getLevelSceneType()));
        this.gameplayBus.publish(new UnlockLevelEvent(this.data.getLevelSceneType().getNextLevel()));
    }

    public void render(float delta) {
        if (this.cutscene != null && !this.cutscene.isFinished()) {
            this.cutscene.render(delta);
        }
    }

    public void dispose() {
        this.listenerManager.clear();
    }

    public void reset() {
        this.levelCompleted = false;
        this.spawnTimer = 0f;
        this.initialSpawnDone = false;

        this.data.reset();
        this.listenerManager.clear();
        this.subscribeEvents();

        if (this.cutscene != null) this.cutscene.reset();
        if (this.hud != null) this.hud.reset();

        this.waitingStart = true;
        this.waitingEnd = false;
        this.waitTimer = 0f;
        this.countdownStarted = false;
        this.countdownActive = false;
        this.countdownTimer = 0f;
        this.countdownStep = 0;
        this.nextWavePending = false;
        this.nextWaveDelayTimer = 0f;
        this.currentAliveEnemies = 0;
    }
}
