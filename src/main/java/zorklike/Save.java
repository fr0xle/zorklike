package zorklike;

import java.io.*;
import java.nio.file.*;
import java.util.Scanner;
import java.util.stream.Stream;
import java.util.List;
import java.util.Iterator;

//what info do i need saved?
//inventory
//current room
//room inventories
//whether furniture and rooms are unlocked or not
//i could probably just save the items and use that info on load! each item is entirely unique, so it stands to reason that if the savedata has an item in the inventory that is in a locked room in a locked chest, both the room and chest must be unlocked. i have to loop through each furn inventory and if an item in the save inventory is in there, i delete it and unlock the furniture and the room
//nvm lol the connection class is more specific rooms dont just unlock they have sides that are unlocked (itll work for furniture tho)
//instead of saving items save entire room list and change it on load. DO THIS DO THIS DO THIS RAAAH


class SaveObj implements Serializable {
	private static final long serialVersionUID = Zorklike.VERSION;
	public List<Item> inventory;
	public Room curRoom;
	public List<Room> rooms;

	public SaveObj(List<Item> inventory, Room curRoom, List<Room> rooms) {
		this.inventory=inventory;
		this.curRoom=curRoom;
		this.rooms=rooms;
	}
}

public class Save {
	private static final Path SAVE_DIR = Paths.get("saves");
	public Save() {
		try {
			Files.createDirectories(SAVE_DIR);
		}
		catch (IOException e) {
			System.out.println("Couldn't create directory: " + e.getMessage());
		}
	}

	public void saveGame(Scanner scan) {
		System.out.print("Enter save name [default=save, if you want that just hit enter]: ");
		String fileName = scan.nextLine().trim();
		if (fileName.isEmpty()) fileName = "save";

		Path targetFile = resolveUniqueFile(fileName);
		SaveObj object = new SaveObj(Zorklike.inventory,Zorklike.curRoom,Zorklike.rooms);

		try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(targetFile))) {
			out.writeObject(object);
			System.out.println("Saved to " + targetFile.getFileName());
		}
		catch (IOException e) {
			System.out.println("Failed during saving: " + e.getMessage());
		}
	}

	public void loadGame(Scanner scan) {
		listSaves();
		System.out.print("What save would you like to load? ");
		String save = scan.nextLine().trim();
		if (!save.endsWith(".ser")) save += ".ser";

		Path testFile = SAVE_DIR.resolve(save);
		if (!Files.exists(testFile)||Files.isDirectory(testFile)) {
			System.out.println("Save not found.");
			return;
		}

		try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(testFile))) {
			SaveObj object = (SaveObj) in.readObject();
			Zorklike.inventory = object.inventory;
			Zorklike.curRoom = object.curRoom;
			Zorklike.rooms = object.rooms;
			
			System.out.println("Loaded " + save + "!");
		}
		catch (IOException | ClassNotFoundException e ) {
			System.out.println("Failed to load: " + e.getMessage());
		}
	}

	public void listSaves() {
		System.out.println("SAVES:");
		if (Files.notExists(SAVE_DIR)||!Files.isDirectory(SAVE_DIR)) {
			System.out.println("NO SAVE DIRECTORY");
			return;
		}

		try (Stream<Path> files = Files.list(SAVE_DIR)) {
			var saveList = files
				.filter(p -> p.toString().endsWith(".ser"))
				.map(p -> p.getFileName().toString().replaceFirst("\\.ser$",""))
				.sorted()
				.toList();
			if (saveList.isEmpty()) {
				System.out.println("NO SAVES");
			}
			else {
				for (int i=0;i<saveList.size();i++) {
					System.out.println((i+1) + ": " + saveList.get(i));
				}
			}
		}
		catch (IOException e) {
			System.out.println("Couldn't list saves: " + e.getMessage());
		}
	}

	public void deleteSave(Scanner scan) {
		listSaves();
		System.out.print("Which save would you like to delete? ");
		String fileName = scan.nextLine().trim();
		if (fileName.isEmpty()) return;
		if (!fileName.endsWith(".ser")) fileName += ".ser";

		//normalize to prevent changing directories
		Path targetFile = SAVE_DIR.resolve(fileName).normalize();
		if (!targetFile.startsWith(SAVE_DIR.normalize())||Files.isDirectory(targetFile)) {
			System.out.println("Invalid save name.");
			return;
		}

		try {
			if (Files.deleteIfExists(targetFile)) {
				System.out.println("Deleted save file: " + fileName);
			}
			else {
				System.out.println("Save not found: " + fileName);
			}
		}
		catch (IOException e) {
			System.out.println("Failed to delete save with error: " + e.getMessage());
		}
	}

	private Path resolveUniqueFile(String fileName) {
		String stripName = fileName.replaceFirst("\\.ser$","");
		Path candidate = SAVE_DIR.resolve(stripName + ".ser");
		int count = 1;

		while (Files.exists(candidate)) {
			candidate = SAVE_DIR.resolve(stripName + "-" + count + ".ser");
			count++;
		}
		return candidate;
	}
}
