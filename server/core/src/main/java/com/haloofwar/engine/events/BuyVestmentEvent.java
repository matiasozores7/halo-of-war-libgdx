package com.haloofwar.engine.events;

import com.haloofwar.common.enumerators.VestmentType;

public class BuyVestmentEvent {
	public final VestmentType vestmentType;
	
	public BuyVestmentEvent(VestmentType vestmentType) {
		this.vestmentType = vestmentType;
	}
}
