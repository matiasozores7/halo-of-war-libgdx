package com.haloofwar.common.enumerators;

import java.util.ArrayList;

import com.haloofwar.engine.Entity;
import com.haloofwar.game.components.VestmentComponent;
import com.haloofwar.game.factories.VestmentFactory;
import com.haloofwar.interfaces.EntityDescriptor;

public enum VestmentType implements EntityDescriptor {

    KRATOS_DEFAULT(
        "Kratos Armor (Default)",
        "La furia del dios de la guerra en su forma clásica. Poder puro sin adornos.",
        "vestments/kratos_default.png", 0,
        PlayerType.KRATOS
    ),

    KRATOS_VIOLET(
        "Kratos Armor (Violet)",
        "Una versión mística de la armadura de Kratos. Refleja su conexión con la oscuridad divina.",
        "vestments/kratos_violet.png", 500,
        PlayerType.KRATOS
    ),

    KRATOS_GREEN(
        "Kratos Armor (Green)",
        "Una variante esmeralda que simboliza resistencia y control interior.",
        "vestments/kratos_green.png", 1000,
        PlayerType.KRATOS
    ),

    MASTERCHIEF_DEFAULT(
        "Master Chief Armor (Default)",
        "La armadura icónica del Spartan, lista para cualquier batalla.",
        "vestments/masterchief_default.png", 0,
        PlayerType.MASTER_CHIEF
    ),

    MASTERCHIEF_VIOLET(
        "Master Chief Armor (Violet)",
        "Una edición especial con tintes violetas, símbolo de prestigio y experiencia.",
        "vestments/masterchief_violet.png",500,
        PlayerType.MASTER_CHIEF
    ),

    MASTERCHIEF_GREEN(
        "Master Chief Armor (Green)",
        "El clásico color del Jefe Maestro, reflejando su espíritu combativo y lealtad.",
        "vestments/masterchief_green.png", 1000,
        PlayerType.MASTER_CHIEF
    );

    private final String name;
    private final String description;
    private final String path;
    private final int price;
    private final PlayerType playerType;
    
    VestmentType(String name, String description, String path, int price, PlayerType playerType) {
        this.name = name;
        this.description = description;
        this.path = path;
        this.price = price;
        this.playerType = playerType;
    }

    @Override
    public String getName() {
        return this.name;
    }

    public String getDescription() {
        return this.description;
    }

    @Override
    public String getPath() {
        return this.path;
    }
    
    public PlayerType getPlayerType() {
		return this.playerType;
	}
    
    public VestmentComponent getComponent() {
		return new VestmentComponent(this);
	}
    
    public int getPrice() {
		return this.price;
	}
    
    public static ArrayList<Entity> getAllVestmentEntityByPlayer(PlayerType playerType) {
    	ArrayList<Entity> entities = new ArrayList<>();
    	
    	for (VestmentType vestment : VestmentType.values()) {
    		if(vestment.getPlayerType().equals(playerType)) {
    			entities.add(VestmentFactory.create(vestment));
    		}
		}
    	
    	return entities;
    }
    
    public static VestmentType getDefaultByPlayerType(PlayerType type) {
    	if(type.equals(PlayerType.KRATOS)) {
			return KRATOS_DEFAULT;
		} else {
			return MASTERCHIEF_DEFAULT;
    		
    	}
    }
    
    public static VestmentType getByName(String name) {
    	boolean found = false;
    	int i = 0;
    	VestmentType vestment = null;
    	
    	while(!found && i < VestmentType.values().length) {
			if(VestmentType.values()[i].getName().equals(name)) {
				found = true;
				vestment = VestmentType.values()[i];
			}
			i++;
		}
    	
    	return vestment;
    }
}
