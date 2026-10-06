package com.example.contactsfx;

/** A contact of the agenda. In the file, each contact is a line: name;email;phone */
public class Contact {
    private String name;
    private String email;
    private String phone;

    public Contact(String name, String email, String phone) {
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    /** Creates a contact from a line of the file. */
    public static Contact fromLine(String line) {
        String[] parts = line.split(";");
        return new Contact(parts[0], parts[1], parts[2]);
    }

    /** Returns the line that represents this contact in the file. */
    public String toLine() {
        return name + ";" + email + ";" + phone;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    /** The ListView shows the result of toString() */
    @Override
    public String toString() {
        return name;
    }
}
