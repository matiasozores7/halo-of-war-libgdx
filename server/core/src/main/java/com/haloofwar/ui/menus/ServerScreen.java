package com.haloofwar.ui.menus;

import com.haloofwar.common.context.GameContext;
import com.haloofwar.common.enumerators.Background;
import com.haloofwar.common.enumerators.PlayerType;
import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.EventListenerManager;
import com.haloofwar.engine.events.PortInUseEvent;
import com.haloofwar.engine.events.StartGameEvent;
import com.haloofwar.engine.events.online.StartGameEventOnline;
import com.haloofwar.engine.utils.RandomUtils;
import com.haloofwar.game.components.TransformComponent;
import com.haloofwar.launcher.GameInitializer;
import com.haloofwar.network.GameController;
import com.haloofwar.ui.Menu;

public class ServerScreen extends Menu{
	
	private final EventListenerManager listeners = new EventListenerManager();
    private final GameController controller;
	
	public ServerScreen(final GameContext context, final GameController controller) {
		super(context, "Corriendo Servidor", Background.PORTAL_MENU);
		this.controller = controller;
		this.listeners.add(this.globalBus, StartGameEvent.class, this::onStartGameEvent);
		this.listeners.add(this.globalBus, PortInUseEvent.class, this::onPortInUse);
	}
	
    private void onStartGameEvent(StartGameEvent event) {
    	this.listeners.clear();
		this.context.createGameplay();
		
    	Entity kratos = this.context.getFactories().getPlayerFactory().create(RandomUtils.generateUniqueId(), PlayerType.KRATOS);
    	Entity masterchief = this.context.getFactories().getPlayerFactory().create(RandomUtils.generateUniqueId(), PlayerType.MASTER_CHIEF);
		GameInitializer.initializeGameplay(this.context, kratos, masterchief, this.controller);
		
		final int kratosId = kratos.getComponent(TransformComponent.class).identifier;
		final int masterchiefId = masterchief.getComponent(TransformComponent.class).identifier;
		
		this.context.getGameplay().getBus().publish(new StartGameEventOnline(kratosId, masterchiefId));
	}
	
	private void onPortInUse(PortInUseEvent event) {
		this.updateTitle("No se ha podido correr el servidor...");
	}
	
	@Override
	public void hide() {
		this.listeners.clear();
	}

    @Override
    public void dispose(){
        super.dispose();
        this.listeners.clear();
    }
}
