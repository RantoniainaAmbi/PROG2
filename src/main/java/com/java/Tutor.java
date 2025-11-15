package com.java;

import java.time.LocalDate;

public class Tutor extends Person {
    private String relationDescription;

    public Tutor(int id, String lastName, String firstName, LocalDate birthDate,
                 String email, String phone, String relationDescription) {
        super(id, lastName, firstName, birthDate, email, phone);
        this.relationDescription = relationDescription;
    }
}
