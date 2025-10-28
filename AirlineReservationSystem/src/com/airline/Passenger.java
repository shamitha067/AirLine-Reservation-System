package com.airline;

import java.io.Serializable;

public class Passenger implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private int age;
    private String gender;
    private String phone;
    private String email;

    public Passenger(String name, int age, String gender, String phone, String email) {
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.phone = phone;
        this.email = email;
    }

    // getters
    public String getName() { return name; }
    public int getAge() { return age; }
    public String getGender() { return gender; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }

    @Override
    public String toString() {
        return String.format("%s, %d, %s, Phone:%s, Email:%s", name, age, gender, phone, email);
    }
}
