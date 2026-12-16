package com.haloofwar.ui.hud;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.haloofwar.engine.cameras.GameStaticCamera;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.ui.HUD;
import com.haloofwar.ui.components.HUDComponent;
import com.haloofwar.ui.components.Popup;

public class LobbyHUD extends HUD{
	
	private final Popup[] popups;
    
    public LobbyHUD(
		final HUDComponent[] components,
		final Popup[] popups,
        final GameStaticCamera camera,
        final SpriteBatch batch,
        final EventBus gameplayBus
    ) {
    	super(components, camera, batch, gameplayBus);
    	this.popups = popups;

    }

    @Override
    public void render(float delta) {
    	super.render(delta);
    	this.batch.begin();
    	for (Popup popup : this.popups) {
			popup.render();
		}
    	this.batch.end();
    }

	@Override
	public void update(float delta) {
	}
}
