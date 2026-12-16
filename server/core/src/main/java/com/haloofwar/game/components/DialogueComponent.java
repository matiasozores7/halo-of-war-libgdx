package com.haloofwar.game.components;

import com.badlogic.gdx.graphics.Texture;

public class DialogueComponent implements Component {
	public final String[] LINES;
	public int currentLine;
	public final Texture avatar;
	
    public DialogueComponent(final String[] LINES, final Texture avatar) {
        this.LINES = LINES;
        this.currentLine = 0;
        this.avatar = avatar;
    }
}
