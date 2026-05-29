package com.banking.model;

import java.time.LocalDate;

/**
 * OOP — Extends BaseModel (inherits id, createdAt, updatedAt).
 * Represents the personal profile linked 1:1 to a User.
 */
public class Client extends BaseModel {

    private Long userId;
    private String firstName;
    private String middleName;
    private String lastName;
    private String suffix;
    private String gender;
    private LocalDate dateOfBirth;

    public Client() {}

    @Override
    public String toAuditJson() {
        return String.format(
            "{\"first_name\":\"%s\",\"last_name\":\"%s\",\"gender\":\"%s\",\"dob\":\"%s\"}",
            firstName, lastName, gender, dateOfBirth);
    }

    public String getFullName() {
        StringBuilder sb = new StringBuilder(firstName);
        if (middleName != null && !middleName.isBlank()) sb.append(" ").append(middleName);
        sb.append(" ").append(lastName);
        if (suffix != null && !suffix.isBlank()) sb.append(" ").append(suffix);
        return sb.toString();
    }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getMiddleName() { return middleName; }
    public void setMiddleName(String middleName) { this.middleName = middleName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getSuffix() { return suffix; }
    public void setSuffix(String suffix) { this.suffix = suffix; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
}
