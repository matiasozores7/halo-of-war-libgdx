package com.haloofwar.game.components;

public class HealthComponent implements Component{
    private int maxHealth;
    private int currentHealth;
    private int shield;

    public boolean alive = true;

    public HealthComponent(int maxHealth) {
        this.maxHealth = maxHealth;
        this.currentHealth = this.maxHealth;
    }

    public void affectHealth(int amount) {
        if (amount == 0 || !alive) return;

        if (amount > 0) {
            int damage = amount;

            if (this.shield > 0) {
                int absorbed = Math.min(shield, damage);
                this.shield -= absorbed;
                damage -= absorbed;
            }

            if (damage > 0) {
                this.currentHealth -= damage;
                if (this.currentHealth <= 0) {
                    this.currentHealth = 0;
                    this.alive = false;
                }
            }
        }


        else {
            int heal = -amount;
            this.currentHealth += heal;
            if (this.currentHealth > this.maxHealth)
                this.currentHealth = this.maxHealth;
        }
    }



    public int getCurrentHealth() {
        return this.currentHealth;
    }

    public int getMaxHealth() {
        return this.maxHealth;
    }
    
    public int getShield() {
		return this.shield;
	}

    public void setShield(int shield) {
    	if(this.shield > 0) {
    		this.shield += shield;
    	} else {
			this.shield = shield;
		}
	}
    
    public boolean isAlive() {
        return this.alive;
    }
    
    public boolean reset() {
    	boolean respawn = !this.alive;
    	
    	this.currentHealth = this.maxHealth;
    	this.shield = 0;
    	this.alive = true;
    	
    	return respawn;
    }
}