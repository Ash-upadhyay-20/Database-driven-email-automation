package org.example.model;

public class Contact {
    private int id;
    private String firstName;
    private String email;

    public Contact(int id, String firstName, String email) {
        this.id = id;
        this.firstName = firstName;
        this.email = email;
    }
    public int getId() {
        return id;
    }
    public String getFirstName(){
        return firstName;
    }
    public String getEmail() {
        return email;
    }
}
