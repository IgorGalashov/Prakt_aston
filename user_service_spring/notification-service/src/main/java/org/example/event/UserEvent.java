package org.example.event;

public record UserEvent (
        String operation,
        String email
){
}
