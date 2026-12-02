package zorklike;

//i need to add subjective verbs (i.e. things like "door" where itll assume you mean the most recently mentioned door)
//fuck no im so done with this T_T

//import statements
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Scanner;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Zorklike {
	//version number
	public static final long VERSION = 1L;
	//init variables
	static Scanner scan;
	static Dictionary dictionary;
	static Save saver;
	static enum Type {
		KEY,
		//cd was something but ive lowkey scrapped the idea
		CD,
		WEAPON,
		RANDOM,
		WIN,
	};
	public static List<Item> inventory;
	public static List<Room> rooms;
	//current room variable (for travel)
	public static Room curRoom;
	//abstract command method
	@FunctionalInterface
	public static interface Command {
		int command(String action, ArrayList<String> objects, ArrayList<String> targets);
	}
	//hashmap for commands
	public static HashMap<String, Command> commandHashMap;
	public static final String redBackground = "\033[41m";
	public static final String resetFormatting = "\033[0m";
	public static final String blueColor = "\u001B[34m";
	public static final String boldBlueColor = "\033[1;34m";
	public static final String boldRedColor = "\033[1;31m";
	public static final String purpleColor = "\u001B[35m";
	public static final String greenColor = "\u001B[32m";
	public static final String greenBackground = "\u001B[42m";
	public static final String yellowColor = "\u001B[33m";
	public static final String yellowBackground = "\u001B[43m";
	public static final String cyanColor = "\u001B[36m";
	public static final String blueBackground = "\u001B[44m";
	public static final String blackColor = "\u001B[30m";
	public static final String brightYellowColor = "\033[0;93m";
	public static final String cyanBackground = "\033[46m";
	public static final String boldWhiteColor = "\033[1;37m";
	public static final String italics = "\033[3m";
	public static final String clear = "\033[H\033[2J";
	// custom functions
	public static boolean containsExactWord(String mainStr, String word) {
		if(mainStr==null||word==null){return false;}
		// \\b is a regex word boundary
		// Pattern.CASE_INSENSITIVE makes it not case sensitive
		Pattern pattern = Pattern.compile("\\b" + Pattern.quote(word) + "\\b",Pattern.CASE_INSENSITIVE);
		// System.out.println("main="+mainStr+"\npattern="+pattern+"\n");
		Matcher matcher = pattern.matcher(mainStr);
		return matcher.find();
	}

	// entry plug
	public static void main(String[] args) {
		//declare init variables
		boolean run = true;
		inventory = new ArrayList<Item>();
		rooms = new ArrayList<Room>();
		commandHashMap = new HashMap<String, Command>();
		scan = new Scanner(System.in);
		//create rooms

		//front hallway (requires key and axe from all connections)
		rooms.add(new Room("hallway","front hallway","the hallway connecting to the front door",new Connection("front","living room",false,"key"),new Connection("right","kitchen",true)));
		//hallway items
		rooms.get(0).addFurniture(new Furniture("table","wooden table", "A wooden table stands in the corner",false,true,new Item(Type.KEY,"key","simple key","A small silver key. It feels cold to the touch.",true,0,0,null),new Item(Type.WEAPON,"axe","fireaxe","A hefty red and yellow axe similar to those that the local fire department uses. How did this end up here?",true,10,100,null)), new Furniture("computer","personal computer","A personal computer sits on the ground.",true,false,new Item(Type.WIN,"trophy","a golden trophy","A golden trophy. You win the game!",true,0,0,null)).addRequirements("flash drive","computer key"));
		// in front of you, the living room, to your right, the kitchen

		//living room
		rooms.add(new Room("living room","the living room","what a comfy room",new Connection("back","hallway",true,"key","axe"),new Connection("right","dining room",true)));
		//living room items
		rooms.get(1).addFurniture(new Furniture("iron chest","a iron chest","An iron chest sits in the center of the room.",true,false,new Item(Type.RANDOM,"lint","ball of lint","A ball of lint.",false,0,0,null)).addRequirements("chest key"));

		// behind you, front hallway

		//the kitchen
		rooms.add(new Room("kitchen","the kitchen","i bet plenty of yummy food was made here", new Connection("left","hallway",true),new Connection("front","dining room",true)));
		//kitchen items
		rooms.get(2).addFurniture(new Furniture("countertop","a marble countertop","the marble glistens",false,true,new Item(Type.CD,"flash drive","small red 16gb flash drive","A small red flash drive, labeled \"Daravi 16GB\". A ring attached at the back of the drive lets you push the port outwards and pull it inwards.",true,0,0,"123.cmd"),new Item(Type.KEY,"chest key","a key for a locked chest","its cold to the touch",true,0,0,null)));

		//the dining room FINISH CONNECTING THIS PLEASE WITH THE OTHER ROOMS THEY DONT HAVE CONECTIONS TO IT
		rooms.add(new Room("dining room","the dining room","what a comfortable home", new Connection("left","living room",true),new Connection("back","kitchen",true)));
		//dining room furniture
		rooms.get(3).addFurniture(new Furniture("dining table","a large dining table","A dining table made from expensive-looking wood. A glass chandelier hangs from the ceiling.",false,true),new Furniture("wooden crate","a small wooden crate","an out-of-place wooden crate sits in the corner.",true,false,new Item(Type.KEY,"computer key","a key for a personal computer","i always thought physical computer keys were cool",true,0,0,null)).addRequirements("axe"));

		//init curRoom
		curRoom = rooms.get(0);

		//init dictionary
		dictionary = new Dictionary();

		//init saver
		saver = new Save();

		//command and populate hashmap
		//inventory
		Command checkInventory = (String action, ArrayList<String> targets, ArrayList<String> objects) -> {
			if (inventory.size()==0) {
				System.out.println("Peeking into your backpack, you find nothing.");
				return 0;
			}
			else {
				System.out.println("You have a total of " + inventory.size() + " items in your backpack.");
				int current = 1;
				for (Item item : inventory) {
					String[] check = item.getDescription().split("");
					if (check[0].toLowerCase().equals("a") || check[0].toLowerCase().equals("e") || check[0].toLowerCase().equals("i") || check[0].toLowerCase().equals("o") || check[0].toLowerCase().equals("u")) {
						System.out.println(current + ": An " + item.getDescription() + ".");
					}
					else {
						System.out.println(current + ": A " + item.getDescription() + ".");
					}
					current++;
				}
				return 0;
			}
		};
		commandHashMap.put("inventory",checkInventory);
		commandHashMap.put("backpack",checkInventory);

		//check items
		Command checkItemList = (String action, ArrayList<String> targets, ArrayList<String> objects) -> {
			for (String itemName : dictionary.getItemNames()) {
				System.out.println(itemName);
			}
			return 0;
		};
		commandHashMap.put("list",checkItemList);

		//look around
		Command lookAround = (String action, ArrayList<String> objects, ArrayList<String> targets) -> {
			curRoom.getInfo(null);
			return 0;
		};
		commandHashMap.put("around",lookAround);

		//movement using go or move
		Command moveRooms = (String action, ArrayList<String> objects, ArrayList<String> targets) -> {
			if (targets!=null) {
				if (targets.size() > 1) {
					System.out.println(redBackground + "Hey, you can only travel to one room per command. Slow down. I will only move you to the first room in that list. My god. Talk about impatient." + resetFormatting);
				}
				Connection[] connectionList = curRoom.getConnections();
				for (Connection connect : connectionList) {
					// multi word target gets here then just doesnt print anything.... why???
					if (containsExactWord(targets.get(0),connect.getName())) {
						if (connect.isOpen()) {
							boolean roomExists = false;
							for (Room room : rooms) {
								if (containsExactWord(targets.get(0),room.getName())) {
									roomExists = true;
									curRoom = room;
									System.out.print("You are now in " + room.getName() + ". " + room.getDescription() + ".\n");
									curRoom.getInfo(null);
									return 0;
								}
							}
							if (!roomExists) {
								System.out.println(redBackground + "ERROR: ROOM " + targets.get(0) + " DOES NOT EXIST." + resetFormatting);
							}
						}
						else {
							System.out.println("That door is locked. You need:");
							int i=0;
							for (String req : connect.getRequirements()) {
								i++;
								System.out.println("    " + boldBlueColor + i + ": " + resetFormatting + req);
							}
							return 0;
						}
					}
				}
			}
			System.out.println("Nuh uh");
			return 0;
		};
		commandHashMap.put("go",moveRooms);
		commandHashMap.put("move",moveRooms);
		//movement using directions
		Command moveDirection = (String action, ArrayList<String> objects, ArrayList<String> targets) -> {
			String act = action;
			if (act.equals("foreward") || act.equals("forewards")) {
				act = "front";
			}
			else if (act.equals("backwards") || act.equals("backward")) {
				act = "back";
			}
			for (Connection connect : curRoom.getConnections()) {
				if (connect.getSide().equals(act)) {
					if (connect.isOpen()) {
						String name = connect.getName();
						String[] upper = name.split("");
						upper[0] = upper[0].toUpperCase();
						String fixed = String.join("",upper);
						for (Room room : rooms) {
							if (containsExactWord(name,room.getName())) {
								curRoom = room;
								System.out.print("You are now in " + fixed + ". " + room.getDescription() + ".\n");
								curRoom.getInfo(null);
								return 0;
							}
						}
					}
					else {
						System.out.println("That door is locked. You need:");
						int i=0;
						for (String req : connect.getRequirements()) {
							i++;
							System.out.println("    " + boldBlueColor + i + ": " + resetFormatting + req);
						}
						return 0;
					}
				}
			}
			System.out.println("You can't walk through a wall...");
			return 0;
		};
		for (String command : Dictionary.directions) {
			commandHashMap.put(command,moveDirection);
		}

		//grabbing items
		Command grabItem = (String action, ArrayList<String> objects, ArrayList<String> targets) -> {
			List<Furniture> furnl = curRoom.getFurnL();
			if (objects==null) {
				if (targets!=null) {
					for (Iterator<String> x=targets.iterator();x.hasNext();) {
						boolean itemInRoom = false;
						String curTarget = x.next();
						for (int y=0;y<furnl.size();y++) {
							Furniture curfurn = furnl.get(y);
							List<Item> iteml = curfurn.getItemL();
							List<String> requirements = curfurn.getRequirements();
							if (requirements==null) {
								for (Iterator<Item> z=iteml.iterator();z.hasNext();) {
									Item item = z.next();
									if (containsExactWord(curTarget,item.getName())) {
										inventory.add(item);
										z.remove();
										System.out.println("You grab the " + item.getName() + " and put it into your backpack.");
										itemInRoom = true;
										break;
									}
								}
							}
							else {
								System.out.println("It's locked. No can do, buckaroo.");
							}
						}
						if (!itemInRoom) {
							System.out.println(redBackground + "There is no " + curTarget + " item in this room." + resetFormatting);
						}
					}
				}
				else {
					System.out.println("Nah");
				}
			}
			else {
				for (Iterator<String> x=objects.iterator();x.hasNext();) {
					boolean itemInRoom = false;
					String curObject = x.next();
					for (int y=0;y<furnl.size();y++) {
						Furniture curfurn = furnl.get(y);
						List<Item> iteml = curfurn.getItemL(); List<String> requirements = curfurn.getRequirements();
						if (requirements==null) {
							for (Iterator<Item> z=iteml.iterator();z.hasNext();) {
								Item item = z.next();
								if (containsExactWord(curObject,item.getName())) {
									inventory.add(item);
									z.remove();
									System.out.println("You grab the " + item.getName() + " and put it into your backpack.");
									itemInRoom = true;
									break;
								}
							}
						}
						else {
							System.out.println("It's locked. No can do, buckaroo.");
						}
					}
					if (!itemInRoom) {
						System.out.println(redBackground + "There is no " + curObject + " item in this room." + resetFormatting);
					}
				}
			}
			return 0;
		};
		for (String cmd : Dictionary.obtaining) {
			commandHashMap.put(cmd,grabItem);
		}

		//dropping items
		Command drop = (String action, ArrayList<String> objects, ArrayList<String> targets) -> {
			System.out.println("But you need all those items :(");	
			return 0;
		};
		commandHashMap.put("drop",drop);

		//xyzzy
		Command xyzzy = (String action, ArrayList<String> objects, ArrayList<String> targets) -> {
			System.out.println("fuh naw");
			return 0;
		};
		commandHashMap.put("xyzzy",xyzzy);

		//quit
		Command quit = (String action, ArrayList<String> objects, ArrayList<String> targets) -> {
			System.out.print("Are you sure you want to quit? Your progress will not be saved. If you wish to save, please say \"save\". [y/n/save] ");
			String input = scan.nextLine();
			if (input.equalsIgnoreCase("y")||input.equalsIgnoreCase("yes")) {
				System.out.println(blueBackground + "Byebye!" + resetFormatting);
				System.exit(0);
			}
			else if (input.equalsIgnoreCase("n")||input.equalsIgnoreCase("no")) {
				System.out.println("Ok!");
				return 0;
			}
			else if (input.equalsIgnoreCase("save")) {
				commandHashMap.get("save").command(null,null,null);
			}
			return 0;
		};
		commandHashMap.put("quit",quit);

		//save
		Command	save = (String action, ArrayList<String> objects, ArrayList<String> targets) -> {
			saver.saveGame(scan);
			return 0;
		};
		commandHashMap.put("save",save);

		//load
		Command load = (String action, ArrayList<String> objects, ArrayList<String> targets) -> {
			saver.loadGame(scan);
			return 0;
		};
		commandHashMap.put("load",load);

		//list saves
		Command saves = (String action, ArrayList<String> objects, ArrayList<String> targets) -> {
			saver.listSaves();
			return 0;
		};
		commandHashMap.put("saves",saves);

		//delete saves
		Command delete = (String action, ArrayList<String> objects, ArrayList<String> targets) -> {
			saver.deleteSave(scan);
			return 0;
		};
		commandHashMap.put("delete",delete);

		//examine an object/item
		Command examine = (String action, ArrayList<String> objects, ArrayList<String> targets) -> {
			if (!(targets==null && objects==null)) {
				//examining an object in the inventory
				if (targets==null) {
					for (String object : objects) {
						boolean itemFound = false;
						for (Item item : inventory) {
							if (containsExactWord(object,item.getName())) {
								System.out.println(item.getExtendedDescription());
								itemFound = true;
								break;
							}
						}
						if (!itemFound) {
							System.out.println("The " + object + " isn't in your inventory, sorry!");
						}
					}
				}
				//examining a room
				else if (targets!=null) {
					boolean checkRooms = dictionary.searchRooms(targets.get(0).toLowerCase());
					//boolean roomSuccess = false;
					boolean checkFurniture = dictionary.searchFurniture(targets.get(0).toLowerCase());
					//boolean furnSuccess = false;
					//examining rooms
					if (checkRooms) {
						targets.removeIf(target -> target.equalsIgnoreCase("door"));
						if (targets.size() > 1) {
							System.out.println("You've only got one set of eyes, so you can only peer in one room. I'll only let you look at the first room you listed.");
						}
						for (Room room : rooms) {
							if (containsExactWord(targets.get(0),room.getName())) {
								room.getInfo(curRoom.getConnections());
								//roomSuccess = true;
							}
						}
					}
					//examining furniture
					else if (checkFurniture) {
						List<Furniture> furnl = new ArrayList<Furniture>();
						for (Room room : rooms) {
							List<Furniture> rfurnl = new ArrayList<Furniture>(room.getFurnL());
							for (Furniture furn : rfurnl) {
								furnl.add(furn);
							}
						}
						for (String target : targets) {
							boolean isInRoom = false;
							for (Furniture furn : furnl) {
								if (containsExactWord(furn.getName(),target)) {
									for (Furniture furnr : curRoom.getFurnL()) {
										if (containsExactWord(furn.getName(),furnr.getName())) {
											isInRoom = true;
											System.out.println("You examine the " + furn.getName() + ":");
											System.out.println("    " + furn.getExtendedDescription());
											if (!furn.isOpen()) {
												System.out.println("    You need the following to open it:");
												int i=0;
												for (String req : furn.getRequirements()) {
													i++;
													System.out.println("        " + boldBlueColor + i + ": " + resetFormatting + req);
												}
											}
											List<Item> citeml = furn.getItemL();
											if (furn.isOpen()) {
												if (citeml!=null) {
													List<String> tempNameStorage = new ArrayList<String>();
													for (Item it : citeml) {
														String itnm = it.getName();
														String firstLetter = itnm.substring(0,1).toLowerCase();
														if ("aeiou".contains(firstLetter)) {
															tempNameStorage.add("an " + itnm);
														}
														else {
															tempNameStorage.add("a " + itnm);
														}
													}
													if (tempNameStorage.size()>1) {
														tempNameStorage.set(tempNameStorage.size()-1,"and " + (tempNameStorage.get(tempNameStorage.size()-1)));
													}
													else if (tempNameStorage.size()>2) {
														if (furn.isContainer()) {
															System.out.println("    Inside, there is " + String.join(", ",tempNameStorage) + ".");
														}
														else {
															System.out.println("    On top, there is " + String.join(", ",tempNameStorage) + ".");
														}
													}
													else {
														if (furn.isContainer()) {
															if (tempNameStorage.size()>0){
																System.out.println("    Inside, there is " + String.join(" ",tempNameStorage) + ".");
															}
															else {
																System.out.println("There is nothing inside.");
															}
														}
														else {
															if (tempNameStorage.size()>0) {
																System.out.println("    On top, there is " + String.join(" ",tempNameStorage) + ".");
															}
															else {
																System.out.println("There is nothing on it.");
															}
														}
													}
												}
											}
											else {
												System.out.println("    You try to peer inside, but it is closed.");
											}
											//furnSuccess = true;
										}
									}
								}
							}
							if (!isInRoom)	{
								System.out.println("There is no " + target + " in this room.");
							}
						}
					}
				}
			}
			else {
				System.out.println("No clue what you're trying to examine, sorry.");
			}
			return 0;
		};
		commandHashMap.put("examine",examine);
		commandHashMap.put("look",examine);
		commandHashMap.put("peer",examine);

		//find command
		Command find = (String action, ArrayList<String> objects, ArrayList<String> targets) -> {
			if (objects==null && targets==null) {
				System.out.println("Find... what, exactly?");
			}
			else {
				System.out.println("Not telling!!!! :P");
			}
			return 0;
		};
		commandHashMap.put("find",find);
		
		//close command
		Command close = (String action, ArrayList<String> objects, ArrayList<String> targets) -> {
			System.out.println("Nah, I'm not gonna close that. Mainly because I don't know how or why I would implement that. Sorry.");
			return 0;	
		};
		commandHashMap.put("close",close);
		//do this
		//open/unlocking
		// ok so what ya gotta do (because items and rooms can be both objects and items) is this
		/* 
			 if the target is an openable and there is no object, search entire inventory for required items and ask the user if they want to use all the items
			 if object is item and target is openable, use the object to try and open the target
			 if target is openable and item is object, use the target to try and open the object
			 also add logic for already unlocked doors
			 */
		Command open = (String action, ArrayList<String> objects, ArrayList<String> targets) -> {
			//there can only be one unlocker
			//therefore, if there are more than one unlockable, return that you cant do that.
			//if there is at least one unlockable in the total list of targets, return the same error as before
			int itemIsTarget = -1;
			if (targets!=null) {
				targets.removeIf(target -> target.equalsIgnoreCase("door"));
				itemIsTarget = dictionary.searchItems(targets);
			}
			else {
				System.out.println("You need to specify something to open");
			}
			String openable = "";
			ArrayList<String> unlockers = new ArrayList<>();
			if (itemIsTarget==1) {
				unlockers = targets;
				try {
					openable = objects.get(0);
				}
				catch (NullPointerException err) {
					System.out.println(redBackground + "Not sure you said that right, did you include a word to separate the object you want to open with what you want to open it with? (i.e. \"open the door with the key\")" + resetFormatting);
					return 0;
				}
			}
			else if (itemIsTarget==0) {
				unlockers = objects;
				try {
					openable = targets.get(0);
				}
				catch (NullPointerException err) {
					System.out.println(redBackground + "Not sure you said that right, did you include a word to separate the object you want to open with what you want to open it with? (i.e. \" open the door with the key \")" + resetFormatting);
					return 0;
				}
		}
			else if (itemIsTarget==2) {
				System.out.println("Please refrain from using openable objects as keys.");
			}
			else if (itemIsTarget==-1) {
				System.out.println(redBackground + "error on opening" + resetFormatting);
			}
			boolean checkRooms = dictionary.searchRooms(openable);

			if (checkRooms) {
				Connection[] clist = curRoom.getConnections();
				for (Connection connection : clist) {
					if (containsExactWord(openable,connection.getName())) {
						if (!connection.isOpen()) {
							if (unlockers!=null) {
								//if user specifies what to use to open the door
								for (String unlocker : unlockers) {
									boolean itemInInv = false;
									for (Iterator<Item> i=inventory.iterator();i.hasNext();) {
										Item item = i.next();
										if (containsExactWord(unlocker,item.getName())) {
											itemInInv = true;
											if (connection.useItem(unlocker)) {
												i.remove();
												System.out.print("You successfully used the " + unlocker + ".");	
											}
											else {
												System.out.println("You can't use the" + unlocker + " in that way.");
											}
										}
									}
									if (!itemInInv) {
										System.out.println("You look through your backpack, but cannot find the " + unlocker + ".");
									}
								}
								if (connection.getRequirements().size()!=0) {
									System.out.println("\nThis door still needs the following items to open:");
									for (String requirement : connection.getRequirements()) {
										System.out.println(requirement);
									}
								}
								else {
									System.out.println(" The door is now open.");
								}
								return 0;	
							}
							else {
								//if the user doesn't specify, check inventory for required items and use them (PLEASE ADD A CONFIRMATION MESSAGE SO THE USER DOESNT GET RID OF ITEMS THEY WANT FOR SOMETHING ELSE)
								List<String> reqItems = new ArrayList<String>();
								for (Item item : inventory) {
									for (String requirement : connection.getRequirements()) {
										if (item.getName().equalsIgnoreCase(requirement)) {
											reqItems.add(item.getName());
										}
									}
								}
								if (reqItems.size()==0) {
									System.out.println("You don't have the necessary items to open this door. LOOOOOOOSERRRRRR!!!!");
									return 0;
								}
								else {
									System.out.println("The items in your inventory that match the requirements for opening this door are:");
									int i = 0;
									for (String item : reqItems) {
										i++;
										System.out.println("    " + boldBlueColor + i + ": " + resetFormatting + item);
									}
									System.out.print("Would you like to use these items to open the door? [y/n] ");
									String input = scan.nextLine();
									if (input.equalsIgnoreCase("y") || input.equalsIgnoreCase("yes")) {
										for (String item : reqItems) {
											connection.useItem(item);
										}
										System.out.println("You used the items. The door is now open.");
										return 0;
									}
									else {
										System.out.println("You don't use the items. The door remains closed.");
										return 0;
									}
								}
							}
						}
					}
				}
			}
			else {
				//furniture unlocking
				List<Furniture> furnl = curRoom.getFurnL();
				for (Furniture furn : furnl) {
					if (containsExactWord(openable, furn.getName())) {
						if (!furn.isOpen()) {
							if (unlockers!=null) {
								//if user specifies what to use to open the furniture
								for (String unlocker : unlockers) {
									boolean itemInInv = false;
									for (Item item : inventory) {
										if (containsExactWord(unlocker,item.getName())) {
											itemInInv = true;
											System.out.println(unlocker);
											if (furn.useItem(unlocker)) {
												System.out.print("You successfully used the " + unlocker + ".");
											}
											else {
												System.out.println("You can't use the " + unlocker + " in that way.");
											}
										}
									}
									if (!itemInInv) {
										System.out.println("You search through your backpack for the " + unlocker + ", but you cannot find it.");
									}
								}
								if (furn.getRequirements().size()!=0) {
									System.out.println("\nThis " + furn.getName() + " still needs the following items to open:");
									for (String requirement : furn.getRequirements()) {
										System.out.println(requirement);
									}
								}
								else {
									System.out.println(" The " + furn.getName() + " is now open.");
								}
								return 0;
							}
							else {
								List<String> reqItems = new ArrayList<String>();
								for (Item item : inventory) {
									for (String requirement : furn.getRequirements()) {
										if (item.getName().equalsIgnoreCase(requirement)) {
											reqItems.add(item.getName());
										}
									}
								}
								if (reqItems.size()==0) {
									System.out.println("You don't have the necessary items to open this " + furn.getName() + ". LOOOOOOOSERRRRRR!!!!");
									return 0;
								}
								else {
									System.out.println("The items in your inventory that match the requirements for opening this " + furn.getName() + " are:");
									int i = 0;
									for (String item : reqItems) {
										i++;
										System.out.println("    " + boldBlueColor + i + ": " + resetFormatting + item);
									}
									System.out.print("Would you like to use these items to open the " + furn.getName() + "? [y/n] ");
									String input = scan.nextLine();
									if (input.equalsIgnoreCase("y") || input.equalsIgnoreCase("yes")) {
										for (String item : reqItems) {
											furn.useItem(item);
										}
										System.out.println("You used the items. the " + furn.getName() + " is now open.");
										return 0;
									}
									else {
										System.out.println("You don't use the items. The " + furn.getName() + " remains closed.");
										return 0;
									}
								}
							}
						}
					}
				}
			}
			System.out.println("Sorry, I'm not quite sure what you're trying to open.");
			return 0;
		};
		commandHashMap.put("open",open);
		commandHashMap.put("unlock",open);
		commandHashMap.put("use",open);

		//game running
		while (run) {
			//input

			// action
			String action = null;

			// target (usually not items)
			ArrayList<String> targets = new ArrayList<String>();

			// object (will not be room; if action is go or forward or any movement verb, it will use target not object)
			ArrayList<String> objects = new ArrayList<String>();

			System.out.print(greenColor + "> ");
			String input = scan.nextLine();
			// parser logic
			ArrayList<String> tokenized = new ArrayList<String>(Arrays.asList(input.split(" ")));
			// delete action and all words before action after setting action variable
			int index = -1;
			for (int i=0;i<tokenized.size();i++) {
				String token = tokenized.get(i);
				for (String verb : Dictionary.actions) {
					if (token.equalsIgnoreCase(verb)) {
						action = token.toLowerCase();
						index = i;
						break;
					}
				}
				// will loop until it finds an action verb
				if (index!=-1) break;
			}
			if (action!=null) {
				if (index==-1) {
					// literally isnt possible
					System.out.println("yo how the fuck");
				}
				else {
					// deletes all words before action word and the action word from the tokenized arraylist
					tokenized.subList(0,index+1).clear();
				}
				// remove unneccessary words (highkey forgot how this code works idk man)
				tokenized.removeIf(token ->
						Arrays.stream(Dictionary.useless)
						.anyMatch(u -> u.equalsIgnoreCase(token))
						);
				//remove list words (and and ,)
				tokenized.removeIf(token ->
						Arrays.stream(Dictionary.flags)
						.anyMatch(u -> u.equalsIgnoreCase(token))
						);
				boolean objAndTarg = false;
				// if there is a splitter word, that means there is an object and a target in the sentence
				for (String item : tokenized) {
					for (String compare : Dictionary.splitters) {
						if (item.equalsIgnoreCase(compare)) {
							objAndTarg = true;
						}
					}
				}
				// if there is an object and a target
				if (objAndTarg) {
					ArrayList<String> targetList = new ArrayList<String>();
					ArrayList<String> objectList = new ArrayList<String>();
					ArrayList<String> firstList = new ArrayList<String>();
					ArrayList<String> secondList = new ArrayList<String>();
					boolean firstDone = false;
					boolean swap = false;
					for (Iterator<String> i=tokenized.iterator();i.hasNext();) {
						String token = i.next();
						if (token.equalsIgnoreCase("open")) {
							action="open";
							swap=true;
							firstDone = true;
							i.remove();
						}
						else {
							boolean isSplitter = false;
							for (String compare : Dictionary.splitters) {
								if (token.equalsIgnoreCase(compare)) {
									isSplitter = true;
									break;
								}
							}
							if (isSplitter) {
								i.remove();
								firstDone = true;
							}
							else {
								if (!firstDone) {
									firstList.add(token);
								}
								else {
									secondList.add(token);
								}
							}
						}
					}
					int i=0;
					while (i<firstList.size()) {
						String currentWord = firstList.get(i).toLowerCase();
						String foundWord = null;
						int matchedWordAmount = 0;
						for (int length=firstList.size()-i;length>0;length--) {
							List<String> subList = firstList.subList(i,i+length);
							String checkingPhrase = String.join(" ",subList).toLowerCase();

							if (dictionary.searchFurniture(checkingPhrase) || dictionary.searchRooms(checkingPhrase)) {
								foundWord = checkingPhrase;
								matchedWordAmount = length;
								break;
							}
						}
						if (foundWord==null) {
							foundWord = currentWord;
							matchedWordAmount = 1;
						}
						targetList.add(foundWord);
						i+=matchedWordAmount;
					}
					i=0;
					while (i<secondList.size()) {
						String currentWord = secondList.get(i).toLowerCase();
						String foundWord = null;
						int matchedWordAmount = 0;
						for (int length=secondList.size()-i;length>0;length--) {
							List<String> subList = secondList.subList(i,i+length);
							String checkingPhrase = String.join(" ",subList).toLowerCase();

							if (dictionary.searchItems(new ArrayList<>(List.of(checkingPhrase)))==1||dictionary.searchItems(new ArrayList<>(List.of(checkingPhrase)))==2) {
								foundWord = checkingPhrase;
								matchedWordAmount = length;
								break;
							}
						}
						if (foundWord==null) {
							foundWord = currentWord;
							matchedWordAmount = 1;
						}
						objectList.add(foundWord);
						i+=matchedWordAmount;
					}
					// end of updated
					if (targetList.size() > 0) {
						if (!swap) {
							targets.addAll(targetList);
						}
						else {
							objects.addAll(targetList);
						}
					}
					else {
						targets.clear();
					}
					if (objectList.size() > 0) {
						if (!swap) {
							objects.addAll(objectList);
						}
						else {
							targets.addAll(objectList);
						}
					}
					else {
						objects.clear();
					}
				}
				// if there is only an object or a target
				else {
					int i = 0;
					while (i<tokenized.size()) {
						String currentWord = tokenized.get(i).toLowerCase();
						if (currentWord.matches("(?i)fore?ward?s?") || currentWord.equalsIgnoreCase("front")) {
							action = "front";
							i++;
							continue;
						}
						if (currentWord.matches("(?i)back?ward?s?") || currentWord.equalsIgnoreCase("back")) {
							action = "back";
							i++;
							continue;
						}
						if (currentWord.matches("(?i)righ?t")) {
							action = "right";
							i++;
							continue;
						}
						if (currentWord.matches("(?i)left?")) {
							action = "left";
							i++;
							continue;
						}
						if (currentWord.equalsIgnoreCase("inventory") || currentWord.equalsIgnoreCase("backpack")) {
							action = "inventory";
							i++;
							continue;
						}
						if (currentWord.equalsIgnoreCase("around")) {
							action = "around";
							i++;
							continue;
						}
						

						String foundWord = null;
						boolean isFurnitureOrRoom = false;
						int matchedWordAmount = 0;
						// match words, use entire tokenized list and remove 1 word until it makes sense
						for (int length=tokenized.size()-i;length>0;length--) {
							List<String> subList = tokenized.subList(i,i+length);
							String checkingPhrase = String.join(" ",subList).toLowerCase();

							if (dictionary.searchFurniture(checkingPhrase) || dictionary.searchRooms(checkingPhrase)) {
								foundWord = checkingPhrase;
								isFurnitureOrRoom = true;
								matchedWordAmount = length;
								break;
							}
							else if (dictionary.searchItems(new ArrayList<>(List.of(checkingPhrase)))==1||dictionary.searchItems(new ArrayList<>(List.of(checkingPhrase)))==2) {
								foundWord = checkingPhrase;
								matchedWordAmount = length;
								break;
							}
						}
						// fallback, if nothing matched, add at least something
						if (foundWord==null) {
							foundWord = currentWord;
							matchedWordAmount = 1;
						}

						// give the word to either targets or objects
						if (isFurnitureOrRoom) {
							targets.add(foundWord);
						}
						else {
							objects.add(foundWord);
						}

						// go foreward by the amount of words in the name
						i+=matchedWordAmount;
					}
				}

				//response
				// debug
				/*System.out.println("action: " + action);
				System.out.println("target(s):");
				for (String target : targets) {
					System.out.print(target + targets.size() + ",");
				}
				System.out.println();
				System.out.println("object(s):");
				for (String object : objects) {
					System.out.print(object + objects.size() + ",");
				}
				System.out.println();*/
				//command
				System.out.print(resetFormatting);
				if (objects.size()==0) {
					objects=null;
				}
				if (targets.size()==0) {
					targets=null;
				}
				for (Item item : inventory) { 
					if (item.getName().equalsIgnoreCase("trophy")) {
						System.out.println("Yay you win hooray!");
						System.exit(0);
					}
				}
				commandHashMap.get(action).command(action,objects,targets);
			}
			else {
				System.out.println(redBackground + "Sorry, not quite sure what \"" + input + "\" means. Try again?" + resetFormatting);
			}
		}
	}
}
