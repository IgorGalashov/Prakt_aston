package org.example.notification.dto;

public class EmailRequestDto {
    private String email;
    private String operation; // "CREATE" или "DELETE"

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }
}