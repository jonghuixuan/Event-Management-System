/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;
import java.util.List;
import java.util.ArrayList;
import java.io.*;
import java.util.function.Function;
import java.util.UUID;

public class FileStorage {
    private static final String DATA_DIR = "data/";
    private static final String BACKUP_DIR = "data/backup/";
    
    // Static initiallizer to create directories
    static{
        new File(DATA_DIR).mkdirs();
        new File(BACKUP_DIR).mkdirs();
    }
    
    // Constructor
    public FileStorage(){
        // Ensure directories exists
        new File(DATA_DIR).mkdirs();
    }

    private static String getFullPath(String filename){
        if (filename.startsWith("data/")) {
            return filename;
        }
        // Otherwise add data/ prefix
        return DATA_DIR + filename;
    }
    
    // Generic read method
    public static <T> List<T> readFromFile(String filename, Function<String, T> parser){
        List<T> items = new ArrayList<>();
        String fullPath = getFullPath(filename);
        File file = new File (fullPath);
        System.out.println("=== FILESTORAGE READ ===");
        System.out.println("Input filename: " + filename);
        System.out.println("Full path: " + file.getAbsolutePath());
        System.out.println("File exists: " + file.exists());
        System.out.println("File length: " + file.length() + " bytes");

        if(!file.exists()){
            return items; // return empty list if file doesn't exists
        }
        
        try(BufferedReader reader = new BufferedReader(new FileReader(file))){
            String line;
            while((line = reader.readLine()) != null){
                line = line.trim();
                if(!line.isEmpty() && !line.startsWith("#")){
                    try{
                        items.add(parser.apply(line));
                    } catch(Exception e){
                        System.err.println("Error parsing line: " + line);
                    }
                }
            }
        } catch(IOException e){
            System.err.println("Error reading file: " + filename);
        }
        return items;
    }
    
    // Generic write method
    public static <T> void writeToFile(String filename, List<T> items, Function<T, String> formatter){
        String fullPath = getFullPath(filename);
        // Create backup
        backupFile(fullPath);
        
        try(BufferedWriter writer = new BufferedWriter (new FileWriter(fullPath))){
            for(T item : items){
                String line = formatter.apply(item);
                writer.write(line);
                writer.newLine();
            }
            System.out.println("Successfully wrote " + items.size() + " items to file");
        } catch(IOException e){
            System.err.println("Error writing to file: " + filename);
        }
    }
    
    // Append a single line
    public static void appendToFile(String filename, String line) { 
        String fullPath = getFullPath(filename);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fullPath, true))){
            writer.write(line);
            writer.newLine();
            System.out.println("Appended to file: " + fullPath);
        } catch(IOException e){
            System.err.println("Error appending to file: " + filename);
        }
    }
    // Create backup of file before overwriting
    private static void backupFile(String fullPath){
        File source = new File(fullPath);
        if(source.exists()){
            String timestamp = String.valueOf(System.currentTimeMillis());
            File backup = new File(BACKUP_DIR + source.getName() + "." + timestamp + ".bak");
            source.renameTo(backup);
            System.out.println("Created backup: " + backup.getName());
        }
    }
    
    // Generate unique ID
    public static String generateId(String prefix) { 
        return prefix + System.currentTimeMillis()+ "_" + UUID.randomUUID().toString().substring(0,4);
    }
    
    // Generate numeric ID (for int data fields)
    public static int generateNumericId(String filename, List<?> items){
        return items.size() + 1001; // Simple: count + base
    }
    
    // Find by ID
    public static <T> T findById(List<T> items, String id, Function<T, String> idExtractor) { 
        return items.stream()
                .filter(item -> idExtractor.apply(item).equals(id))
                .findFirst()
                .orElse(null);
    }
    
    // Check if file exists
    public static boolean fileExists(String filename){
        String fullPath = getFullPath(filename);
        return new File(fullPath).exists();
    }
    
    // Delete File
    public static boolean deleteFile(String filename){
        String fullPath = getFullPath(filename);
        File file = new File(fullPath);
        if (file.delete()) {
            System.out.println("Deleted file: " + fullPath);
            return true;
        }
        return false;
    }
    
    // Clear all content of a file
    public static void clearFile(String filename){
        String fullPath = getFullPath(filename);
        try(PrintWriter writer = new PrintWriter(fullPath)){
            writer.print("");
        } catch(FileNotFoundException e){
            System.err.println("Error clearing file: " + filename);
        }
    }
}
