package sds.service;

import java.io.*;
import java.util.ArrayList;

public class FileService {

    public static void save(Object obj, String file) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(obj);
        } catch (Exception e) {
            System.out.println("Save failed");
        }
    }

    public static Object load(String file) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return ois.readObject();
        } catch (Exception e) {
            return null;
        }
    }
}