package com.demo.application.data;

import java.time.LocalDateTime;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.PastOrPresent;
import javax.validation.constraints.Size;

/**
 * Message entity representing an application status message.
 * <p>
 * The newest of these messages is always displayed in the About view. Each
 * message has a message content and a date stamp.
 */
@Entity
public class Message extends AbstractEntity {

    @Column(name = "message")
    @NotNull
    @Size(max = 255)
    private String message = "";

    @Column(name = "date_stamp")
    @NotNull
    @PastOrPresent

    private LocalDateTime dateStamp = LocalDateTime.now();

    public Message() {
    }

    /**
     * Constructs a new Message with the specified message and date stamp.
     *
     * @param message
     *            the message content
     * @param dateStamp
     *            the date and time the message was created
     */
    public Message(String message, LocalDateTime dateStamp) {
        setMessage(message);
        setDateStamp(dateStamp);
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getDateStamp() {
        return dateStamp;
    }

    public void setDateStamp(LocalDateTime dateStamp) {
        this.dateStamp = dateStamp;
    }
}
