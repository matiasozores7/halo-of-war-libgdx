package com.haloofwar.engine.events;

import com.haloofwar.common.enumerators.VestmentType;

public class EquipVestmentEvent {
	public final VestmentType vestmentType;
	
	public EquipVestmentEvent(VestmentType vestmentType) {
		this.vestmentType = vestmentType;
	}
}
