import java.io.*;
import java.util.*;

/**
 * Manages game state persistence (save/load functionality).
 * Handles saving and loading player inventory and game progress to a JSON file.
 */
public class GameState {
    
    private static final String SAVE_FILE = "savegame.json";
    
    /**
     * Saves the current game state to a file.
     * @param items List of inventory items to save
     * @param playerX Player's X coordinate
     * @param playerY Player's Y coordinate
     * @param currentRoom Current room name (e.g., "bedroom" or "hallway")
     */
    public static void saveGame(List<String> items, double playerX, double playerY, String currentRoom) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(SAVE_FILE))) {
            StringBuilder json = new StringBuilder();
            json.append("{\n");
            json.append("  \"items\": [");
            
            for (int i = 0; i < items.size(); i++) {
                json.append("\"").append(items.get(i)).append("\"");
                if (i < items.size() - 1) json.append(", ");
            }
            
            json.append("],\n");
            json.append("  \"playerX\": ").append(playerX).append(",\n");
            json.append("  \"playerY\": ").append(playerY).append(",\n");
            json.append("  \"currentRoom\": \"").append(currentRoom).append("\"\n");
            json.append("}");
            
            writer.print(json.toString());
            System.out.println("Game saved successfully!");
        } catch (IOException e) {
            System.err.println("Error saving game: " + e.getMessage());
        }
    }
    
    /**
     * Loads the game state from a file.
     * @return A map containing "items" (List), "playerX" (Double), "playerY" (Double), and "currentRoom" (String)
     */
    public static Map<String, Object> loadGame() {
        Map<String, Object> gameData = new HashMap<>();
        
        File file = new File(SAVE_FILE);
        if (!file.exists()) {
            System.out.println("No save file found. Starting new game.");
            return gameData; // Return empty map
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(SAVE_FILE))) {
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line);
            }
            
            String json = content.toString();
            parseJSON(json, gameData);
            System.out.println("Game loaded successfully!");
        } catch (IOException e) {
            System.err.println("Error loading game: " + e.getMessage());
        }
        
        return gameData;
    }
    
    /**
     * Simple JSON parser for game state data.
     * Extracts items array, playerX, playerY, and currentRoom from JSON.
     * @param json JSON string to parse
     * @param gameData Map to populate with parsed data
     */
    private static void parseJSON(String json, Map<String, Object> gameData) {
        // Parse items array
        List<String> items = new ArrayList<>();
        int itemsStart = json.indexOf("\"items\": [") + 10;
        int itemsEnd = json.indexOf("]", itemsStart);
        String itemsStr = json.substring(itemsStart, itemsEnd);
        
        if (!itemsStr.trim().isEmpty()) {
            String[] itemArray = itemsStr.split(",");
            for (String item : itemArray) {
                String cleaned = item.trim().replaceAll("\"", "");
                if (!cleaned.isEmpty()) {
                    items.add(cleaned);
                }
            }
        }
        gameData.put("items", items);
        
        // Parse playerX
        int xStart = json.indexOf("\"playerX\": ") + 11;
        int xEnd = json.indexOf(",", xStart);
        gameData.put("playerX", Double.parseDouble(json.substring(xStart, xEnd).trim()));
        
        // Parse playerY
        int yStart = json.indexOf("\"playerY\": ") + 11;
        int yEnd = json.indexOf(",", yStart);
        gameData.put("playerY", Double.parseDouble(json.substring(yStart, yEnd).trim()));
        
        // Parse currentRoom
        int roomStart = json.indexOf("\"currentRoom\": \"") + 16;
        int roomEnd = json.indexOf("\"", roomStart);
        gameData.put("currentRoom", json.substring(roomStart, roomEnd));
    }
    
    /**
     * Deletes the save file to start a fresh game.
     */
    public static void deleteSaveFile() {
        File file = new File(SAVE_FILE);
        if (file.exists() && file.delete()) {
            System.out.println("Save file deleted.");
        }
    }
}
