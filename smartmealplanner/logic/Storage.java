package smartmealplanner.logic;
import smartmealplanner.model.*;
import java.io.*;

public class Storage {

    // Save the entire AppState to a file
    public static void save(AppState state, File f) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(f))) {
            out.writeObject(state);
        }
    }

    // Load AppState from a file
    public static AppState load(File f) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            return (AppState) in.readObject();
        }
    }
}
