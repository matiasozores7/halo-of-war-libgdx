package com.haloofwar.threads;

import java.io.IOException;
import java.net.BindException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;

import com.haloofwar.common.enumerators.Direction;
import com.haloofwar.common.enumerators.FireArmType;
import com.haloofwar.common.enumerators.MeleeWeaponType;
import com.haloofwar.common.enumerators.ObjectType;
import com.haloofwar.common.enumerators.PlayerType;
import com.haloofwar.common.enumerators.VestmentType;
import com.haloofwar.interfaces.Weapon;
import com.haloofwar.network.GameController;
import com.haloofwar.network.components.Client;

public class ServerThread extends Thread {
	private boolean end = false;
	private DatagramSocket socket;
	private int port = 5000;
	private GameController controller;

	public ServerThread(GameController controller) {
        this.controller = controller;

        try {
            this.socket = new DatagramSocket(this.port);
        } catch (BindException e) {
            System.err.println("El puerto " + this.port + " ya está en uso.");
            this.controller.portInUse();
            this.socket = null;
            this.end = true;
            return;
        } catch (SocketException e) {
            e.printStackTrace();
        }

	}

    @Override
    public void run() {  
    	if(this.socket == null) {
    		return;
    	}
    	
    	do {
            byte[] data = new byte[1024];
            DatagramPacket packet = new DatagramPacket(data, data.length);

            try {
                this.socket.receive(packet);
                this.processMessage(packet);
            } catch (SocketException e) {
                if (!this.end) {
                	e.printStackTrace();
                }
                
                this.end = true;
            } catch (IOException e) {
                if (!this.end) {
                    e.printStackTrace();
                }
            }
    	} while(!this.end);
    }

	private void processMessage(DatagramPacket packet) {
		String message = new String(packet.getData()).trim();
		String[] parts = message.split(":");
		
		switch (parts[0]) {
			case "CreateGame":
				this.createGame(parts, new Client(packet.getAddress(), packet.getPort()));
				break;
			case "JoinGame":
				this.joinGame(new Client(packet.getAddress(), packet.getPort()), parts);
				break;
            case "Disconnect":
                this.controller.removeClient(new Client(packet.getAddress(), packet.getPort()));
                break;
            case "Move":
            	this.move(parts);
                break;
            case "Interact":
            	this.interact(parts);
				break;
            case "BuyWeapon":
            	this.buyWeapon(parts);
            	break;
            case "ChangeWeapon":
            	this.changeWeapon(parts);
            	break;
            case "NextCutscene":
    			this.controller.advanceCutscene();
    			break;
            case "MeleeAttack":
            	this.meleeAttack(parts);
            	break;
            case "SellObject":
            	this.sellObject(parts);
            	break;
            case "BuyVestment":
            	this.buyVestment(parts);
            	break;
            case "EquipVestment":
            	this.equipVestment(parts);
            	break;
            case "Attack":
            	this.attack(parts);
            	break;
		default:
			System.out.println("Condicion inesperada...");
			break;
		}
	}

	public void sendMessage(String message, InetAddress clientIp, int clientPort) {
	    if (this.socket == null || this.socket.isClosed()) {
	        System.err.println("No se puede enviar mensaje: socket cerrado.");
	        return;
	    }
		
        try {
    		byte[] data = message.getBytes();
    		DatagramPacket packet = new DatagramPacket(data, data.length, clientIp, clientPort);
            this.socket.send(packet);
        } catch (IOException e) {
        	 System.err.println("Error enviando mensaje a " + clientIp + ":" + clientPort + " - " + e.getMessage());
        }
	}
	
	private boolean parseBoolean(String str) {
	    if("true".equalsIgnoreCase(str)) {
	    	return true;
	    }
	    
	    if("false".equalsIgnoreCase(str)) {
	    	return false;
	    }
	    
	    throw new IllegalArgumentException("Valor booleano inválido: " + str);
	}

	private Weapon parseWeapon(String name) {
	    Weapon weapon = FireArmType.getByName(name);
	    
	    if(weapon == null) {
	    	weapon = MeleeWeaponType.getByName(name);
	    }
	    
	    if(weapon == null) {
	    	throw new IllegalArgumentException("Arma inválida: " + name);
	    }
	    return weapon;
	}

	private boolean validateParts(String[] parts, int expectedLength, String messageType) {
	    if (parts.length != expectedLength) {
	        System.out.println("Formato inválido de mensaje " + messageType + ": esperado " + expectedLength + " partes, recibido " + parts.length);
	        return false;
	    }
	    return true;
	}
	
	private void createGame(String parts[], Client client) {
		if(!this.validateParts(parts, 2, "CreateGame")){
			return;
		}
		
		final PlayerType playerType = PlayerType.getPlayerByName(parts[1]);
		
		if(playerType == null) {
			System.out.println("Tipo de jugador inválido en CreateGame: " + parts[1]);
			return;
		}
		
		this.controller.createGame(client, playerType);
	}
	
	private void joinGame(Client client, String parts[]) {
		if(!this.validateParts(parts, 2, "JoinGame")){
			return;
		}
		
		final int code = Integer.parseInt(parts[1]);
		this.controller.joinGame(client, code);
	}
	
	private void move(String parts[]) {
    	if(!this.validateParts(parts, 4, "Move")) {
    		return;
    	}
    	
    	final int IDENTIFIER = Integer.parseInt(parts[1]);
    	final Direction DIRECTION = Direction.getByName(parts[2]);
    	boolean PRESSED = this.parseBoolean(parts[3]);
    	
    	this.controller.moveEntity(IDENTIFIER, DIRECTION, PRESSED);
	}
	
	private void interact(String parts[]) {
		if(!this.validateParts(parts, 3, "Interact")) {
			return;
		}
		
		PlayerType type = PlayerType.getPlayerByName(parts[1]);
		boolean isPressed = this.parseBoolean(parts[2]);
		this.controller.interact(type, isPressed);
	}
	
	private void buyWeapon(String parts[]) {
		if(!this.validateParts(parts, 3, "BuyWeapon")) {
    		return;
    	}
    	
    	PlayerType type = PlayerType.getPlayerByName(parts[1]);
        Weapon weaponType = this.parseWeapon(parts[2]);
        
        this.controller.buyWeapon(type, weaponType);
        
	}
	
	private void changeWeapon(String parts[]) {
		if(!this.validateParts(parts, 3, "ChangeWeapon")) {
    		return;
    	}
    	
    	PlayerType playerOnChangeWeapon = PlayerType.getPlayerByName(parts[1]);
    	Weapon weaponOnChangeWeapon = this.parseWeapon(parts[2]);
    	this.controller.changeWeapon(playerOnChangeWeapon, weaponOnChangeWeapon);
	}
	
	private void meleeAttack(String parts[]) {
		if(!this.validateParts(parts, 8, "MeleeAttack")) {
			return;
		}
		
		final int identifier = Integer.parseInt(parts[1]);
		float x = Float.parseFloat(parts[2]);
		float y = Float.parseFloat(parts[3]);
		float width = Float.parseFloat(parts[4]);
		float height = Float.parseFloat(parts[5]);
		int damage = Integer.parseInt(parts[6]);
		float range = Float.parseFloat(parts[7]);
		
		this.controller.meleeAttack(identifier, x, y, width, height, damage, range);
	}
	
	private void sellObject(String parts[]) {
		if(!this.validateParts(parts, 3, "SellObject")) {
			return;
		}
		
		final PlayerType player = PlayerType.getPlayerByName(parts[1]);
		final ObjectType object = ObjectType.getByName(parts[2]);
		
		
		if(object == null || player == null) {
			System.out.println("Ha ocurrido un problema al intentar vender un objeto... | ServerThread - sellObject");
			return;
		} else if (object.equals(ObjectType.MONEDA_DE_ORO)) {
			return;
		}
		
		this.controller.sellObject(player, object);
	}
	
	private void buyVestment(String parts[]) {
		if(!this.validateParts(parts, 2, "BuyVestment")) {
			return;
		}
		
		final VestmentType type = VestmentType.getByName(parts[1]);
		this.controller.buyVestment(type);
	}
	
	private void equipVestment(String parts[]) {
		if(!this.validateParts(parts, 2, "EquipVestment")) {
			return;
		}
		
		final VestmentType type = VestmentType.getByName(parts[1]);
		this.controller.equipVestment(type);
	}
	
	private void attack(String parts[]) {
		if(!this.validateParts(parts, 5, "Attack")) {
			return;
		}
		
		final PlayerType type = PlayerType.getPlayerByName(parts[1]);
		final boolean isPressed = Boolean.parseBoolean(parts[2]);
		final int x = Integer.parseInt(parts[3]);
		final int y = Integer.parseInt(parts[4]);
		
		this.controller.attack(type, isPressed, x, y);
	}
	
	public void terminate() {
        this.end = true;
        if (this.socket != null && !this.socket.isClosed()) {	
            this.socket.close();
        }
        this.interrupt();
    }
}
