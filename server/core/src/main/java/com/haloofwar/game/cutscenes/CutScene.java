package com.haloofwar.game.cutscenes;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.haloofwar.common.enumerators.GameState;
import com.haloofwar.common.enumerators.MusicTrack;
import com.haloofwar.engine.cameras.GameStaticCamera;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.engine.events.GameStateEvent;
import com.haloofwar.engine.events.NextEvent;
import com.haloofwar.engine.events.PeacefulEvent;
import com.haloofwar.engine.events.PlayMusicEvent;
import com.haloofwar.engine.events.StopMusicEvent;
import com.haloofwar.engine.events.StopSoundsEvent;
import com.haloofwar.engine.events.online.NextCutsceneEventOnline;

public class CutScene {
	private final Texture[] images;
	private final SpriteBatch batch;
	private final EventBus bus;
	private final GameStaticCamera camera;
	private int currentIndex = 0;
	private boolean finished = false;
	private boolean started = false;
	private MusicTrack previousMusic;
	
	public CutScene(final CutSceneData data, GameStaticCamera camera, MusicTrack previousMusic) {
		this.images = data.images;
		this.batch = data.batch;
		this.bus = data.bus;
		this.camera = camera;
		this.previousMusic = previousMusic;
		

		this.bus.publish(new PeacefulEvent(true));
		this.bus.publish(new GameStateEvent(GameState.WAITING));
	}

	public void onNext(NextEvent event) {
		if (!event.isPressed() || this.finished) {
			return;
		}

		if (this.currentIndex >= this.images.length - 1) {
			this.finished = true;
			this.bus.publish(new GameStateEvent(GameState.PLAYING));
			this.bus.publish(new PeacefulEvent(false));
			this.bus.publish(new StopMusicEvent());
			this.bus.publish(new StopSoundsEvent());
			this.bus.publish(new PlayMusicEvent(this.previousMusic));
		} else {
			this.currentIndex++;
			this.bus.publish(new StopSoundsEvent());
		}
		
		this.bus.publish(new NextCutsceneEventOnline());
	}

	public void render(float delta) {
		this.batch.setProjectionMatrix(camera.getOrthographic().combined);
		this.batch.begin();
		if (this.currentIndex < this.images.length) {
			this.batch.draw(this.images[this.currentIndex], 0, 0);
		}
		this.batch.end();
	}

	public void update(float delta) {
		if(!this.started) {
			this.started = true;
			this.bus.publish(new StopMusicEvent());
			this.bus.publish(new PlayMusicEvent(MusicTrack.CUTSCENE));
		}
	}

	public boolean isFinished() {
		return finished;
	}
	
	public void reset() {
	    this.currentIndex = 0;
	    this.finished = false;
	    this.started = false;
	    
	    this.bus.publish(new PeacefulEvent(true));
	    this.bus.publish(new GameStateEvent(GameState.WAITING));
	}
}
