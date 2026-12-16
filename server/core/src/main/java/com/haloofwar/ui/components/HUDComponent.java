package com.haloofwar.ui.components;

import com.haloofwar.engine.Entity;
import com.haloofwar.interfaces.Disposable;
import com.haloofwar.interfaces.Renderable;

public interface HUDComponent extends Renderable, Disposable {
	void refresh(final Entity player);
}
