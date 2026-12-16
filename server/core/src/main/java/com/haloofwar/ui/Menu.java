package com.haloofwar.ui;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.haloofwar.common.context.GameContext;
import com.haloofwar.common.enumerators.Background;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.engine.utils.Text;
import com.haloofwar.ui.menus.MenuRenderer;

public abstract class Menu implements Screen {
    protected final GameContext context;
    
    private final MenuRenderer renderer;

    private final Text title;
    private final Texture background;
   
    protected final EventBus globalBus;

    public Menu(
		final GameContext context, 
		final String title, 
		final Background background
    ) {
        this.context = context;
        this.renderer = new MenuRenderer();
        this.title = new Text(title, context.getRender().getFont().getTitleFont());
        this.background = context.getTexture().get(background);
        this.globalBus = context.getGlobalBus();
    }

    @Override
    public void render(float delta) {
        this.renderer.render(
    	    this.context.getRender().getBatch(),
    	    this.background,
    	    this.title
    	);

    }
    
    protected void updateTitle(String newTitle) {
    	this.title.setText(newTitle);
    }


    @Override
    public void resize(int width, int height) {
        this.renderer.resize(width, height);
    }

    @Override public void show() {
    }
   
    @Override public void hide() {

    }
    @Override public void dispose() {

    }
    
    @Override public void pause() {}
    @Override public void resume() {}
}
