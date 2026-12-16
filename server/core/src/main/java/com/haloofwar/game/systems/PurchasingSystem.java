package com.haloofwar.game.systems;

import com.haloofwar.common.context.GameplayContext;
import com.haloofwar.common.enumerators.ObjectType;
import com.haloofwar.common.managers.TextureManager;
import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.PurchaseWeaponEvent;
import com.haloofwar.engine.events.SellObjectRequestEvent;
import com.haloofwar.engine.events.online.BuyWeaponEventOnline;
import com.haloofwar.engine.events.online.SellObjectEventOnline;
import com.haloofwar.game.components.EquipmentComponent;
import com.haloofwar.game.components.InventoryComponent;
import com.haloofwar.game.factories.ObjectFactory;
import com.haloofwar.game.factories.WeaponFactory;

public class PurchasingSystem extends EventSystem {
	private GameplayContext context;
	private TextureManager texture;
	
	public PurchasingSystem(GameplayContext context, TextureManager texture) {
		super(context.getBus());
		this.listenerManager.add(this.bus, PurchaseWeaponEvent.class, this::purchaseWeapon);
		this.listenerManager.add(this.bus, SellObjectRequestEvent.class, this::sellObject);
		this.context = context;
		this.texture = texture;
	}

	private void purchaseWeapon(PurchaseWeaponEvent event) {
		Entity player = this.context.getPlayerByType(event.playerType);
		if (player == null) {
			System.out.println("Ha ocurrido un error al comprar el arma: jugador no encontrado | PurchasingSystem");
			return;
		}
		
		
		InventoryComponent inventory = player.getComponent(InventoryComponent.class);
		final int MONEY = inventory.getItemCount(ObjectType.MONEDA_DE_ORO);
		final int PRICE = event.weapon.getPrice();

		
		if(MONEY < PRICE) {
			return;
		}
		
		final boolean REMOVED = inventory.remove(ObjectType.MONEDA_DE_ORO, PRICE);
		
		if(!REMOVED) {
			System.out.println("Ha ocurrido un error al comprar el arma: no se ha podido quitar el dinero | PurchasingSystem");
			return;
		}
		
        final Entity newWeapon = WeaponFactory.createWeapon(event.weapon);
        
        final EquipmentComponent equipment = player.getComponent(EquipmentComponent.class);
        
        equipment.weaponInventory.add(newWeapon);
        
        
        this.bus.publish(new BuyWeaponEventOnline(event.weapon, event.playerType, event.weapon.getPrice()));
	}
	
	private void sellObject(SellObjectRequestEvent event) {
		Entity player = this.context.getPlayerByType(event.player);
		if (player == null) {
			System.out.println("Ha ocurrido un error al vender el objeto: jugador no encontrado | PurchasingSystem");
			return;
		}
		
		InventoryComponent inventory = player.getComponent(InventoryComponent.class);
		final ObjectType itemType = event.object;
		final int SELL_PRICE = 10;

		if (inventory.getItemCount(itemType) == 0) {
			return;
		}

		boolean removed = inventory.remove(itemType, 1);
		if (!removed) {
			return;
		}

		Entity coin = ObjectFactory.createItemByName(ObjectType.MONEDA_DE_ORO.getName(), this.texture);
		inventory.add(coin, SELL_PRICE);

		this.bus.publish(new SellObjectEventOnline(event.player, event.object, SELL_PRICE));
	}
}
