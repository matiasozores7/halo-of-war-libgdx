package com.haloofwar.common.managers;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class RenderManager {
	private final SpriteBatch batch;
	private final FontManager font;
	
	public RenderManager() {
		this.batch = new SpriteBatch();
		this.font = new FontManager();
	}
	
	public SpriteBatch getBatch() {
		return this.batch;
	}
	
	public FontManager getFont() {
		return this.font;
	}
	
	public void dispose() {
		this.batch.dispose();
		this.font.dispose();
	}
}
