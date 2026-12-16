package com.haloofwar.common.enumerators;

import com.haloofwar.engine.utils.RandomUtils;
import com.haloofwar.interfaces.ArmedEntityDescriptor;
import com.haloofwar.interfaces.Weapon;

public enum EnemyType implements ArmedEntityDescriptor {
	ELITE_INOFENSIVO("Elite", "sprites/elite_inofensivo.png", 2, 8, 0f, 5f, 100),
	ELITE("Elite", "sprites/elite_inofensivo.png", 2, 8, FireArmType.RIFLE_PLASMA_AZUL, 3f, 5f, 100),
	GRUNT("Grunt", "sprites/elite_inofensivo.png", 2, 8, FireArmType.RIFLE_PLASMA_VERDE, 2f, 3f, 70),
	HELIOS("Helios", "sprites/elite_inofensivo.png", 2, 8, FireArmType.BOLA_FUEGO, 3f, 5f, 126, 126, 300),
	POSEIDON("Poseidon", "sprites/elite_inofensivo.png", 2, 8, FireArmType.BOLA_AGUA, 3f, 5f, 133, 128, 500),
	HADES("Hades", "sprites/elite_inofensivo.png", 1, 1, FireArmType.CALAVERA, 3f, 5f, 126, 126, 500),
	ZEUS("Zeus", "sprites/elite_inofensivo.png", 2, 8, FireArmType.RAYO, 3f, 5f, 85, 128, 1000),
	HERMES("Hermes", "sprites/elite_inofensivo.png", 2, 8, FireArmType.VIENTO, 3f, 5f, 85, 128, 500),
	ROBOT("Robot", "sprites/elite_inofensivo.png", 2, 8, FireArmType.RIFLE_PLASMA_ROJA, 3f, 5f, 500);

	private final String name;
	private final String path;
	private final int idleLength;
	private final int walkLength;
	private Weapon weapon;
	private float minShootTimer, maxShootTimer;
	private int width = 32;
	private int height = 32;
	private int health;
	
	
	private EnemyType(final String name, final String path, final int idleLength, final int walkLength, final Weapon weapon, float minShootTimer, float maxShootTimer, int width, int height, int health) {
		this.name = name;
		this.path = path;
		this.idleLength = idleLength;
		this.walkLength = walkLength;
		this.weapon = weapon;
		this.minShootTimer = minShootTimer;
		this.maxShootTimer = maxShootTimer;
		this.width = width;
		this.height = height;
		this.health = health;
	}
	
	private EnemyType(final String name, final String path, final int idleLength, final int walkLength, final Weapon weapon, float minShootTimer, float maxShootTimer, int health) {
		this.name = name;
		this.path = path;
		this.idleLength = idleLength;
		this.walkLength = walkLength;
		this.weapon = weapon;
		this.minShootTimer = minShootTimer;
		this.maxShootTimer = maxShootTimer;
		this.health = health;
	}
	
	private EnemyType(final String name, final String path, final int idleLength, final int walkLength, float minShootTimer, float maxShootTimer, int health) {
		this.name = name;
		this.path = path;
		this.idleLength = idleLength;
		this.walkLength = walkLength;
		this.minShootTimer = minShootTimer;
		this.maxShootTimer = maxShootTimer;
		this.health = health;
	}


	@Override
	public String getPath() {
		return this.path;
	}

	@Override
	public int getIdleLength() {
		return this.idleLength;
	}

	@Override
	public int getWalkLength() {
		return this.walkLength;
	}
	
	@Override
	public String getName() {
		return this.name;
	}

	@Override
	public Weapon getWeapon() {
		return this.weapon;
	}
	
	public static EnemyType getEnemyByCollection(EnemyType[] enemies) {
		if(enemies == null) {
			System.out.println("Ha ocurrido un problema a la hora de generar un enemigo mediante una collecion... | EnemyType");
			return null;
		}
		
		return enemies[RandomUtils.generateInt(enemies.length)];
	}
	
	public float getMinShootTimer() {
		return this.minShootTimer;
	}
	
	public float getMaxShootTimer() {
		return this.maxShootTimer;
	}
	
	@Override
	public int getHeight() {
		return this.height;
	}
	
	@Override
	public int getWidth() {
		return this.width;
	}
	
	public int getHealth() {
		return this.health;
	}
}
