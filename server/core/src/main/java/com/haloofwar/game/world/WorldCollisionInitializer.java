package com.haloofwar.game.world;
	
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.Rectangle;
import com.haloofwar.common.enumerators.LayerType;
import com.haloofwar.common.managers.TextureManager;
import com.haloofwar.engine.Entity;
import com.haloofwar.engine.events.EventBus;
import com.haloofwar.engine.events.NewEntityEvent;
import com.haloofwar.game.factories.ObstacleFactory;
import com.haloofwar.game.factories.PortalFactory;
import com.haloofwar.game.factories.SpawnFactory;
	
	public class WorldCollisionInitializer {
	
	    public static void initializeMapColliders(final MapRenderer map, final TextureManager texture, final EventBus gameplayBus) {
	        initializeLayerEntities(map, texture, gameplayBus, LayerType.PORTAL_LEVEL);
	        initializeLayerEntities(map, texture, gameplayBus, LayerType.PORTAL_SECUNDARIA);
	        initializeLayerEntities(map, texture, gameplayBus, LayerType.PORTAL_EXTRA);
	        initializeLayerEntities(map, texture, gameplayBus, LayerType.SPAWNEABLE);
	        initializeTileColliders(map, gameplayBus);
	    }
	
	    private static void initializeLayerEntities(final MapRenderer map, final TextureManager texture, final EventBus gameplayBus, final LayerType TYPE) {
	        MapLayer layer = map.getMetaData().getTiledMap().getLayers().get(TYPE.getName());
	        if (layer == null) {
	        	return;
	        }
	        
	        for (MapObject object : layer.getObjects()) {
	            if (object instanceof RectangleMapObject) {
	                Rectangle rect = ((RectangleMapObject) object).getRectangle();
	                Entity entity;
	
	                if(TYPE.equals(LayerType.PORTAL_LEVEL) || TYPE.equals(LayerType.PORTAL_SECUNDARIA) || TYPE.equals(LayerType.PORTAL_EXTRA)) {
	                	String teleportationTarget = object.getProperties().get("teleportation", String.class);	
                    	entity = PortalFactory.create(rect, texture, teleportationTarget, TYPE.getAnimated());
                    	gameplayBus.publish(new NewEntityEvent(entity));
	                } else if(TYPE.equals(LayerType.SPAWNEABLE)) {
	                	entity = SpawnFactory.createZone(rect);
                    	gameplayBus.publish(new NewEntityEvent(entity));
	                }
	            }
	        }
	    }
	
	    private static void initializeTileColliders(final MapRenderer map, final EventBus gameplayBus) {
	        for (MapLayer rawLayer : map.getMetaData().getTiledMap().getLayers()) {
	            if (!(rawLayer instanceof TiledMapTileLayer)) {
	            	continue;
	            }
	
	            final TiledMapTileLayer tileLayer = (TiledMapTileLayer) rawLayer;
	
	            for (int x = 0; x < tileLayer.getWidth(); x++) {
	                for (int y = 0; y < tileLayer.getHeight(); y++) {
	                    TiledMapTileLayer.Cell cell = tileLayer.getCell(x, y);
	                    if (cell == null) {
	                    	continue;
	                    }
	
	                    TiledMapTile tile = cell.getTile();
	                    if (tile == null) {
	                    	continue;
	                    }

	                    for (MapObject object : tile.getObjects()) {
	                        if (object instanceof RectangleMapObject) {
	                            Rectangle rect = ((RectangleMapObject) object).getRectangle();
	
	                            Rectangle worldRect = new Rectangle(
	                                    x * tileLayer.getTileWidth() + rect.x,
	                                    y * tileLayer.getTileHeight() + rect.y,
	                                    rect.width,
	                                    rect.height
	                            );
	
	                            final Entity entity = ObstacleFactory.createObstacle(worldRect);
	                            gameplayBus.publish(new NewEntityEvent(entity));
	                        }
	                    }
	                }
	            }
	        }
	    }
	}