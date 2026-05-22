package storage;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.function.Supplier;

public final class FileStorage {
    private FileStorage() {}

    public static <T> void save(String path, T data) {
        try {
            File file = new File(path);
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
                out.writeObject(data);
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to save data: " + path, e);
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T load(String path, Supplier<T> defaultSupplier) {
        File file = new File(path);
        if (!file.exists()) {
            return defaultSupplier.get();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = in.readObject();
            return (T) obj;
        } catch (Exception e) {
            System.err.println("Failed to load data: " + path);
            e.printStackTrace();
            return defaultSupplier.get();
        }
    }
}
