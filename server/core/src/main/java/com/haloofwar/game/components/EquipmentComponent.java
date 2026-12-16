package com.haloofwar.game.components;

import java.util.ArrayList;

import com.haloofwar.engine.Entity;
import com.haloofwar.interfaces.Weapon;

public class EquipmentComponent implements Component {
	public Entity currentWeapon;
	public ArrayList<Entity> weaponInventory;
	
	public EquipmentComponent() {
		this.weaponInventory = new ArrayList<Entity>();
	}

	public boolean isInInventory(final String NAME) {
		boolean found = false;
		int i = 0;
		
		while(i < this.weaponInventory.size() && !found) {
			final NameComponent nameComp = this.weaponInventory.get(i).getComponent(NameComponent.class);

			if(nameComp.name.equals(NAME)) {
				found = true;
			}
		
			i++;
		}
		
		if(this.currentWeapon.getComponent(NameComponent.class).name.equals(NAME)) {
			found = true;
		}
		
		return found;
	}
	
	public Weapon getCurrentWeapon() {
		if(this.currentWeapon.hasComponent(FireArmComponent.class)) {
			return this.currentWeapon.getComponent(FireArmComponent.class).getWeapon();
		} else {
			if(this.currentWeapon.hasComponent(MeleeWeaponComponent.class)) {
				return this.currentWeapon.getComponent(MeleeWeaponComponent.class).getWeapon();
			} else {
				System.out.println("Error, el arma no tiene un componente de arma... | EquipmentComponent");
				return null;
			}
		}
	}
	
	public Entity getEntityCurrentWeapon() {
		return this.getEntityByWeapon(this.getCurrentWeapon());
	}
	
	public Entity getEntityByWeapon(final Weapon weaponType) {
	    if (weaponType == null) {
	        System.out.println("Error: weaponType es null | EquipmentComponent");
	        return null;
	    }

	    final String NAME = weaponType.getName();

	    if (this.currentWeapon != null) {
	        NameComponent currentName = this.currentWeapon.getComponent(NameComponent.class);
	        if (currentName != null && currentName.name.equals(NAME)) {
	            return this.currentWeapon;
	        }
	    }
	    
	    // ESTA MAL CORTA CICLO NATURAL DEL FOR
	    for (Entity weapon : this.weaponInventory) {
	        NameComponent nameComp = weapon.getComponent(NameComponent.class);
	        if (nameComp != null && nameComp.name.equals(NAME)) {
	            return weapon;
	        }
	    }

	    System.out.println("No se encontró el arma con nombre: " + NAME + " | EquipmentComponent");
	    return null;
	}	
	
    public void setCurrentWeapon(final Entity weapon) {
        this.currentWeapon = weapon;
    }

    public void setWeaponInventory(final ArrayList<Entity> weapons) {
        this.weaponInventory.clear();
        if (weapons != null) {
            this.weaponInventory.addAll(weapons);
        }
    }

}
