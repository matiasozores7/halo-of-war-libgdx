package com.haloofwar.game.systems;

import com.haloofwar.common.enumerators.ObjectType;
import com.haloofwar.common.enumerators.PlayerType;
import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.AttackEvent;
import com.haloofwar.engine.events.BuyVestmentEvent;
import com.haloofwar.engine.events.EquipVestmentEvent;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.engine.events.InteractEvent;
import com.haloofwar.engine.events.ResetStatsPlayerEvent;
import com.haloofwar.engine.events.UnlockAchievementEvent;
import com.haloofwar.engine.events.UpdateInventoryEvent;
import com.haloofwar.engine.events.online.AttackEventOnline;
import com.haloofwar.engine.events.online.BuyVestmentEventOnline;
import com.haloofwar.engine.events.online.EquipVestmentEventOnline;
import com.haloofwar.engine.events.online.UpdateHealthEventOnline;
import com.haloofwar.engine.events.online.UpdateVelocityEventOnline;
import com.haloofwar.game.components.AchievementInventoryComponent;
import com.haloofwar.game.components.EquipmentComponent;
import com.haloofwar.game.components.FireArmComponent;
import com.haloofwar.game.components.HealthComponent;
import com.haloofwar.game.components.InventoryComponent;
import com.haloofwar.game.components.MeleeWeaponComponent;
import com.haloofwar.game.components.MovementComponent;
import com.haloofwar.game.components.PlayerComponent;
import com.haloofwar.game.components.TransformComponent;
import com.haloofwar.game.components.VestmentInventoryComponent;

public class PlayerSystem extends EventEntitySystem {
	public PlayerSystem(EventBus bus) {
		super(bus);
		this.listenerManager.add(bus, InteractEvent.class, this::onInteract);
		this.listenerManager.add(bus, UpdateInventoryEvent.class, this::onUpdateInventory);
		this.listenerManager.add(bus, UnlockAchievementEvent.class, this::onUnlockAchievement);
		this.listenerManager.add(bus, BuyVestmentEvent.class, this::onBuyVestment);
		this.listenerManager.add(bus, EquipVestmentEvent.class, this::onEquipVestment);
		this.listenerManager.add(bus, AttackEvent.class, this::onAttack);
		this.listenerManager.add(bus, ResetStatsPlayerEvent.class, this::onResetStats);
	}
	
	private void onResetStats(ResetStatsPlayerEvent event) {
		for (Entity entity : this.entities) {
			HealthComponent hc = entity.getComponent(HealthComponent.class);
			hc.reset();
			
			MovementComponent mc = entity.getComponent(MovementComponent.class); 
			mc.reset();
			
			this.sendNewStats(entity);
		}
	}
	
	private void sendNewStats(Entity entity) {
		final TransformComponent tc = entity.getComponent(TransformComponent.class);
		final MovementComponent mc = entity.getComponent(MovementComponent.class);
		
        this.bus.publish(
                new UpdateVelocityEventOnline(
                    tc.identifier,
                    mc.getCurrentSpeed(),
                    mc.getSpeedDuration()
                )
        );
        
        final HealthComponent health = entity.getComponent(HealthComponent.class);
        
        this.bus.publish(new UpdateHealthEventOnline(tc.identifier, health.getCurrentHealth(), health.getShield(), 0f));
	}
	
	private void onAttack(AttackEvent event) {
		Entity entity = this.getEntityByPlayerType(event.type);
		
		if(entity == null) {
			System.out.println("Ha ocurrido un problema al intentar atacar con un jugador... | PlayerSystem");
			return;
		}
		
		EquipmentComponent equipment = entity.getComponent(EquipmentComponent.class);
		Entity weaponEntity = equipment.getEntityCurrentWeapon();
		
		if (weaponEntity == null) {
	    	return;
	    }

	    if (weaponEntity.hasComponent(FireArmComponent.class)) {
	        FireArmComponent firearm = weaponEntity.getComponent(FireArmComponent.class);
	        TransformComponent transform = entity.getComponent(TransformComponent.class);


	        
	        float dx = event.x - (transform.x + transform.width / 2);
	        float dy = event.y - (transform.y + transform.height / 2);
	        float length = (float) Math.sqrt(dx * dx + dy * dy);
	        
	        if (length > 0) {
	            firearm.dirX = dx / length;
	            firearm.dirY = dy / length;
	        }

	        firearm.wantsToFire = event.isPressed;

	    } else if (weaponEntity.hasComponent(MeleeWeaponComponent.class)) {
	        MeleeWeaponComponent melee = weaponEntity.getComponent(MeleeWeaponComponent.class);
	        melee.wantsToSwing = event.isPressed;
	    }
		
		final PlayerComponent pc = entity.getComponent(PlayerComponent.class);
		pc.isAttacking = event.isPressed;
		this.bus.publish(new AttackEventOnline(pc.type, pc.isAttacking));
	}
	
	private void onEquipVestment(EquipVestmentEvent event) {
		Entity entity = this.getEntityByPlayerType(event.vestmentType.getPlayerType());
		
		if(entity == null) {
			System.out.println("Ha ocurrido un problema al intentar equipar una vestimenta... | PlayerSystem");
			return;
		}
		
		VestmentInventoryComponent vestmentInventory = entity.getComponent(VestmentInventoryComponent.class);
		boolean equiped = vestmentInventory.equipVestment(event.vestmentType);
		
		if(equiped) {
			this.bus.publish(new EquipVestmentEventOnline(event.vestmentType));
		}
	}
	
	private void onBuyVestment(BuyVestmentEvent event) {
		Entity entity = this.getEntityByPlayerType(event.vestmentType.getPlayerType());
		
		if(entity == null) {
			System.out.println("Ha ocurrido un problema al intentar comprar una vestimenta... | PlayerSystem");
			return;
		}
		
		final int PRICE = event.vestmentType.getPrice();
		InventoryComponent inventory = entity.getComponent(InventoryComponent.class);
		final int MONEY = inventory.getItemCount(ObjectType.MONEDA_DE_ORO);
		
		if(MONEY < PRICE) {
			return;
		}
		
		final boolean REMOVED = inventory.remove(ObjectType.MONEDA_DE_ORO, PRICE);
		if(!REMOVED) {
			System.out.println("Ha ocurrido un problema al intentar comprar una vestimenta... | PlayerSystem");
			return;
		}
		
		VestmentInventoryComponent vestmentInventory = entity.getComponent(VestmentInventoryComponent.class);
		vestmentInventory.unlockVestment(event.vestmentType);
		this.bus.publish(new BuyVestmentEventOnline(event.vestmentType));
	}
	
	@Override 
	public void register(Entity entity) {
		if(entity.hasComponent(PlayerComponent.class)) {
			this.entities.add(entity);
		}
	}
	
	private void onUnlockAchievement(UnlockAchievementEvent event) {
		for (Entity entity : this.entities) {
			AchievementInventoryComponent achievementInventory = entity.getComponent(AchievementInventoryComponent.class);
			achievementInventory.unlockAchievement(event.achievement);
		}
	}
	
	private void onInteract(InteractEvent event) {
		boolean hasInteracted = false;
		int i = 0;
		
		while(!hasInteracted && i < this.entities.size()) {
			PlayerType type = this.entities.get(i).getComponent(PlayerComponent.class).type;
			
			if(type.equals(event.playerType)) {
				PlayerComponent playerComp = this.entities.get(i).getComponent(PlayerComponent.class);
				playerComp.isInteracting = event.isPressed();
				hasInteracted = true;
			} else {
				i++;	
			}
		}
	}
	
	private Entity getEntityByIdentifier(final int identifier) {
		boolean found = false;
		int i = 0;
		Entity entity = null;
		
		while(i < this.entities.size() && !found) {
			if(this.entities.get(i).hasComponent(TransformComponent.class)) {
				TransformComponent tc = this.entities.get(i).getComponent(TransformComponent.class);
				if(tc.identifier == identifier) {
					found = true;
					entity = this.entities.get(i);
				} else {
					i++;
				}
			} else {
				i++;
			}
		}
		
		return entity;
	}
	
	private Entity getEntityByPlayerType(final PlayerType playerType) {
		boolean found = false;
		int i = 0;
		Entity entity = null;
		
		while(i < this.entities.size() && !found) {
			PlayerComponent pc = this.entities.get(i).getComponent(PlayerComponent.class);
			if(pc.type.equals(playerType)) {
				found = true;
				entity = this.entities.get(i);
			} else {
				i++;
			}
		}
		
		return entity;
	}
	
	private void onUpdateInventory(UpdateInventoryEvent event) {
		Entity entity = this.getEntityByIdentifier(event.identifier);
		
		if(entity == null) {
			System.out.println("Ha ocurrido un problema al intentar agregar un objeto al inventario... | PlayerSystem");
			return;
		}
		
        InventoryComponent inventory = entity.getComponent(InventoryComponent.class);
        inventory.add(event.item, event.quantity);
	}
}
