/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;
import enums.Enums.UserRole;

public abstract class User {
    protected int id;
    protected String username;
    protected String password;
    protected UserRole role;
    protected String email;
    protected String phone;
    protected String gender;
    
    // Constructor
    public User(int id, String username, String password, UserRole role){       
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.email = "";
        this.phone = "";
        this.gender = "Prefer not to say";
    }

    public User(int id, String username, String password, UserRole role, String email, String phone, String gender){       
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.email = email;
        this.phone = phone;
        this.gender = (gender == null || gender.isEmpty()) ? "Prefer not to say" : gender;
    }
    
    // Getters
    public int getId(){ return id; }
    public String getUsername(){ return username; }
    public String getPassword(){ return password; }
    public String getEmail(){ return email; }
    public String getPhone(){ return phone; }
    public UserRole getRole(){ return role; }
    public String getGender(){ return gender; }
    
    // Setters
    public void setId(int id){ this.id = id; }
    public void setUsername(String username){ this.username = username; }
    public void setPassword(String password){ this.password = password; }
    public void setEmail(String email){ this.email = email; }
    public void setPhone(String phone){ this.phone = phone; }
    public void setRole(UserRole role){ this.role = role; }
    public void setGender(String gender){ this.gender = gender; }
    
   
    public abstract String toFileString();

    public String toString(){
        return "User{userId=" + id + ", username='" + username + "', role=" + role + "}";
    }
}


