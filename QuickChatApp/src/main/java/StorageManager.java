import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class StorageManager {
    private static final String STORAGE_FILE = "stored_messages.json";
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public static void storeMessage(Message msg) {
        List<Message> allStored = loadAllStoredMessages();
        allStored.add(msg);
        try (FileWriter writer = new FileWriter(STORAGE_FILE)) {
            gson.toJson(allStored, writer);
        } catch (IOException e) {
            System.out.println("Error saving message: " + e.getMessage());
        }
    }

    public static List<Message> loadAllStoredMessages() {
        File file = new File(STORAGE_FILE);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        try (FileReader reader = new FileReader(file)) {
            Type listType = new TypeToken<ArrayList<Message>>() {}.getType();
            return gson.fromJson(reader, listType);
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    public static void saveAllStoredMessages(List<Message> messages) {
        try (FileWriter writer = new FileWriter(STORAGE_FILE)) {
            gson.toJson(messages, writer);
        } catch (IOException e) {
            System.out.println("Error updating stored messages: " + e.getMessage());
        }
    }
}