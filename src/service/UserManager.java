/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;
import model.*;
import enums.Enums.UserRole;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

import javax.swing.JComboBox;


public class UserManager {
    private final List<User> userList;
    private User currentUser;
    private static final String USERS_FILE = "data/users.txt";
    
    public UserManager(){
        this.userList = new ArrayList<>();
        this.currentUser = null;
        loadUsersFromFile();
    }
    // Preload Sample Users
    private void loadUsersFromFile(){
        Function<String, User> userParser = (String line) -> {
            String[] parts = line.split("\\|", -1);
            if (parts.length < 5) return null;
            
            int userId = Integer.parseInt(parts[0]);
            String username = parts[1];
            String password = parts[2];
            UserRole role = UserRole.valueOf(parts[3]);
            int roleId = Integer.parseInt(parts[4]);
            
            // Extract email, phone, name if available
            String email = parts.length > 5 ? parts[5] : "";
            String phone = parts.length > 6 ? parts[6] : "";
            String gender = parts.length > 7 ? parts[7] : "Prefer not to say";
            
            User user = null;
            switch(role) {
                case ORGANIZER:
                    String company = parts.length > 8 ? parts[8] : null;
                    user = new Organizer(userId, username, password, roleId, email, phone, gender, company);
                    break;
                case SPEAKER:
                    String bio = parts.length > 8 ? parts[8] : "";
                    String expertise = parts.length > 9 ? parts[9] : "";
                    user = new Speaker(userId, username, password, roleId, email, phone, gender, bio, expertise, new ArrayList<>());
                    break;
                case ATTENDEE:
                    user = new Attendee(userId, username, password, roleId, email, phone, gender);
                    break;
            }
            return user;
        };
        
        userList.clear();
        userList.addAll(FileStorage.readFromFile(USERS_FILE, userParser));
    }
    public void saveUsersToFile(){
        Function <User, String> userFormatter = (User user)->{
            // Base format: userId|username|password|role|roleId|email|phone|name
            String base = user.getId() + "|" +
                        user.getUsername() + "|" +
                        user.getPassword() + "|" +
                        user.getRole().name() + "|";
            
            String roleId = "";
            String extraInfo = "";
            
            if (user instanceof Organizer) {
                roleId = String.valueOf(((Organizer) user).getOrganizerId());
                Organizer org = (Organizer) user;
                extraInfo = "|" + (org.getCompany() != null ? org.getCompany() : "");
            } else if (user instanceof Speaker) {
                roleId = String.valueOf(((Speaker) user).getSpeakerId());
                Speaker speaker = (Speaker) user;
                extraInfo = "|" + speaker.getBio() + "|" + speaker.getExpertise();
            } else if (user instanceof Attendee) {
                roleId = String.valueOf(((Attendee) user).getAttendeeId());
            }
            
            return base + roleId + "|" +
                (user.getEmail() != null ? user.getEmail() : "") + "|" +
                (user.getPhone() != null ? user.getPhone() : "") + "|" +
                (user.getGender() != null ? user.getGender() : "Prefer not to say") +
                extraInfo;
        };
        FileStorage.writeToFile(USERS_FILE, userList, userFormatter);
    
    }
    
    // ----- CRUD OPERATIONS -----
    // CREATE
    public void addUser(User user){
        userList.add(user);
        saveUsersToFile();
    }
    // READ - get all users
    public List<User> getAllUsers(){
        return new ArrayList<>(userList);
    } 

    public List<Speaker> getAllSpeakers() {
        List<Speaker> speakers = new ArrayList<>();
        for (User user : userList) {
            if (user instanceof Speaker) {
                speakers.add((Speaker) user);
            }
        }
        return speakers;
    }

    public JComboBox<String> createSpeakerComboBox() {
        JComboBox<String> speakerCombo = new JComboBox<>();
        speakerCombo.addItem("-- Select Speaker --");
        
        List<Speaker> speakers = getAllSpeakers();
        for (Speaker speaker : speakers) {
            String displayText = speaker.getSpeakerId() + " - " + speaker.getUsername() + " (" + speaker.getExpertise() + ")";
            speakerCombo.addItem(displayText);
        }
        
        return speakerCombo;
    }
    // UPDATE
    public boolean updateUser(int id, String newUsername, String newPassword){
       User user = findUserById(id);
       if(user != null){
           user.setUsername(newUsername);
           user.setPassword(newPassword);
           saveUsersToFile();
           return true;
       }
        
        return false; // user not found
    }
    // DELETE
    public boolean deleteUser(int id){
        for (int i = 0; i < userList.size(); i++){
            if(userList.get(i).getId() == id){
                userList.remove(i);
                saveUsersToFile();
                return true;
            }
        }
        return false; // user not found
    }
    // Find User By Id
    public User findUserById(int id){
        return userList.stream()
                .filter(user -> user.getId() == id)
                .findFirst()
                .orElse(null);
    }
    
    public User findUserByUsername(String username){
        return userList.stream()
                .filter(user -> user.getUsername().equals(username))
                .findFirst()
                .orElse(null);
    }
    
    // ----- Authentication -----
    public User login(String username, String password){
        System.out.println("Username: " + username);
        System.out.println("Password: " + password);
        System.out.println("Total users in list: " + userList.size());
        
        for(User user: userList){
            System.out.println("Checking: " + user.getUsername() + " / " + user.getPassword());
            if (user.getUsername().equals(username) && user.getPassword().equals(password)){
                System.out.println("✅ LOGIN SUCCESS!");
                currentUser = user;
                return user;
            }
        }
        System.out.println("❌ LOGIN FAILED - User not found");
        return null;
    }
    
    public void logout(){
        currentUser = null;
    }
    
    public User getCurrentUser(){
        return currentUser;
    }
    
    public boolean isLoggedIn(){
        return currentUser != null;
    }
    
    // ----- USER VALIDATION (for GUI) -----
    public boolean isUsernameTaken(String username){
        return userList.stream()
                .anyMatch(user -> user.getUsername().equalsIgnoreCase(username));
    }
    
    // ----- ROLE SPECIFIC FIND METHODS -----
    public Organizer findOrganizerById(int orgId){
        for (User user: userList){
            if(user instanceof Organizer){
                Organizer org = (Organizer) user;
                if(org.getOrganizerId() == orgId){
                    return org;
                }
            }
        }
        return null;
    }
    
    public Speaker findSpeakerById(int id){
        User user = findUserById(id);
        return (user instanceof Speaker) ? (Speaker) user : null;
    }
    
    public Attendee findAttendeeById(int id){
        User user = findUserById(id);
        return (user instanceof Attendee) ? (Attendee) user : null;
    }
    
    public List<User> getUsersByRole(UserRole role){
        return userList.stream()
                .filter(user -> user.getRole() == role)
                .collect(Collectors.toList());
    }
    
    // ----- REGISTRATION -----
    public User register(String username, String password, UserRole role, String name){
        // Check if username already exists
        if(isUsernameTaken(username)){
            return null; // GUI show "Username already exists"
        }
        // Generate new ID
        int newUserId = generateUserId();
        int roleId;
        
        User newUser = null;
        switch(role){
        case ORGANIZER:
            roleId = generateNewOrganizerId();  // ← Add this
            newUser = new Organizer(newUserId, username, password, roleId);
            break;
        case SPEAKER:
            roleId = generateNewSpeakerId();    // ← Add this
            newUser = new Speaker(newUserId, username, password, roleId);
            break;
        case ATTENDEE:
            roleId = generateNewAttendeeId();   // ← Add this
            newUser = new Attendee(newUserId, username, password, roleId);
            break;
    }
        userList.add(newUser);
        saveUsersToFile();
        return newUser;
    }
    private int generateUserId() {
        return userList.isEmpty() ? 1001 : userList.get(userList.size() - 1).getId() + 1;
    }
    
    private int generateNewAttendeeId() {
        List<Integer> existingIds = userList.stream()
            .filter(u -> u instanceof Attendee)
            .map(u -> ((Attendee) u).getAttendeeId())
            .collect(Collectors.toList());
        return IdGenerator.generateAttendeeId(existingIds);
    }

    private int generateNewSpeakerId() {
        List<Integer> existingIds = userList.stream()
            .filter(u -> u instanceof Speaker)
            .map(u -> ((Speaker) u).getSpeakerId())
            .collect(Collectors.toList());
        return IdGenerator.generateSpeakerId(existingIds);
    }

    private int generateNewOrganizerId() {
        List<Integer> existingIds = userList.stream()
            .filter(u -> u instanceof Organizer)
            .map(u -> ((Organizer) u).getOrganizerId())
            .collect(Collectors.toList());
        return IdGenerator.generateOrganizerId(existingIds);
    }
    
    // ----- STATISTICS (for dashboard) -----
    public int getUserCount(){
        return userList.size();
    }
    
    public int getUserCountByRole(UserRole role){
        return (int) userList.stream()
                .filter(user -> user.getRole() == role)
                .count();
    }
    
    public String getStatistics(){
        StringBuilder sb = new StringBuilder();
        sb.append("===== User Statistics =====\n");
        sb.append("Total Users: ").append(getUserCount()).append("\n");
        sb.append("Organizers: ").append(getUserCountByRole(UserRole.ORGANIZER)).append("\n");
        sb.append("Attendees: ").append(getUserCountByRole(UserRole.ATTENDEE)).append("\n");
        sb.append("Speakers: ").append(getUserCountByRole(UserRole.SPEAKER)).append("\n");
        return sb.toString();
    }
    
    // ----- DISPLAY -----
    public void displayAllUsers(){
        System.out.println("\n===== USER LIST =====");
        for(User user: userList){
            System.out.println(user);
        }
    }
    
    // toString()
    @Override
    public String toString(){
        return "UserManager {totalUsers = " + getUserCount() + ", currentUser = " 
                + (currentUser != null ? currentUser.getUsername(): "none") + "}";
    }
}

