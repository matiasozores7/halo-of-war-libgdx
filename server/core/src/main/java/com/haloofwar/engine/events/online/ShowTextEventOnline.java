package com.haloofwar.engine.events.online;

public class ShowTextEventOnline {
	public final String message;
	public final int duration;
	
	public ShowTextEventOnline(String message, final int duration) {
		this.message = message;
		this.duration = duration;
	}
}
