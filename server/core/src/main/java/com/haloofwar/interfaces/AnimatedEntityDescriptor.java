package com.haloofwar.interfaces;

public interface AnimatedEntityDescriptor extends EntityDescriptor{
	int getIdleLength();
	int getWalkLength();
	default int getWidth() {
		return 32;
	}
	default int getHeight() {
		return 32;
	}
}
