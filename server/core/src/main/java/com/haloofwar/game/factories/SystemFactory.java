package com.haloofwar.game.factories;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.haloofwar.common.context.GameplayContext;
import com.haloofwar.common.managers.TextureManager;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.game.systems.BulletCollisionSystem;
import com.haloofwar.game.systems.BulletSystem;
import com.haloofwar.game.systems.CollectSystem;
import com.haloofwar.game.systems.CollisionSystem;
import com.haloofwar.game.systems.CrosshairSystem;
import com.haloofwar.game.systems.DamageSystem;
import com.haloofwar.game.systems.DialogueSystem;
import com.haloofwar.game.systems.DropSystem;
import com.haloofwar.game.systems.EnemySystem;
import com.haloofwar.game.systems.EnemyWeaponAISystem;
import com.haloofwar.game.systems.EquipmentSystem;
import com.haloofwar.game.systems.HitboxMeleeSystem;
import com.haloofwar.game.systems.MovementSystem;
import com.haloofwar.game.systems.ObstacleSystem;
import com.haloofwar.game.systems.PickupSystem;
import com.haloofwar.game.systems.PlayerSystem;
import com.haloofwar.game.systems.PortalSystem;
import com.haloofwar.game.systems.PowerUpSystem;
import com.haloofwar.game.systems.PurchasingSystem;
import com.haloofwar.game.systems.RenderSystem;
import com.haloofwar.game.systems.SpawnSystem;
import com.haloofwar.game.systems.SystemCollection;
import com.haloofwar.game.systems.TalkSystem;
import com.haloofwar.game.systems.VelocitySystem;
import com.haloofwar.game.systems.WeaponSystem;

public final class SystemFactory {
	private SystemFactory() {}
	
    public static SystemCollection createGameplaySystems(
        final SpriteBatch batch, final TextureManager texture, final EventBus bus, final GameplayContext context) {

        final SystemCollection systems = new SystemCollection();
        final Object[] allSystems = {
            new MovementSystem(bus),
            new BulletSystem(texture, bus),
            new RenderSystem(bus, batch),
            new CrosshairSystem(bus, batch),
            new CollisionSystem(bus),
            new ObstacleSystem(bus),
            new PickupSystem(bus),
            new BulletCollisionSystem(bus),
            new DamageSystem(bus),
            new DialogueSystem(bus),
            new CollectSystem(bus),
            new PowerUpSystem(bus),
            new EnemyWeaponAISystem(bus),
            new VelocitySystem(bus),
            new EnemySystem(bus),
            new DropSystem(bus, texture),
            new PlayerSystem(bus),
            new PurchasingSystem(context, texture),
            new EquipmentSystem(context, bus),
            new HitboxMeleeSystem(bus),
            new PortalSystem(bus),
            new SpawnSystem(bus),
            new TalkSystem(bus),
            new WeaponSystem(bus)
        };

        for (Object system : allSystems) {
            registerSystem(systems, system);
        }

        return systems;
    }


    public static void registerSystem(final SystemCollection collection, final Object system) {
    	collection.addSystem(system);
    }
}
