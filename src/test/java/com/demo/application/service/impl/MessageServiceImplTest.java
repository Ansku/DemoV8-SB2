package com.demo.application.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.demo.application.data.Message;
import com.demo.application.repository.MessageRepository;
import com.demo.application.service.MessageService;

/**
 * Unit tests for {@link MessageServiceImpl}, focusing on message creation,
 * update, and retrieval behavior.
 */
public class MessageServiceImplTest {

    private MessageService messageService;
    private MessageRepository messageRepository;

    @BeforeEach
    public void setUp() {
        messageRepository = mock(MessageRepository.class);
        messageService = new MessageServiceImpl(messageRepository);
    }

    @Test
    public void updateMessage_withStringPersistsNewMessage() {
        Message saved = new Message("hello", LocalDateTime.now());
        when(messageRepository.save(org.mockito.Mockito.any(Message.class)))
                .thenReturn(saved);

        Message result = messageService.updateMessage("hello");

        ArgumentCaptor<Message> captor = ArgumentCaptor.forClass(Message.class);
        verify(messageRepository).save(captor.capture());

        assertEquals("hello", captor.getValue().getMessage(), "Persisted message should carry the given text");
        assertSame(saved, result, "Service should return the value returned by the repository");
    }

    @Test
    public void updateMessage_withStringRejectsNullMessage() {
        assertThrows(NullPointerException.class,
                () -> messageService.updateMessage((String) null));
    }

    @Test
    public void updateMessage_withNewMessageEntitySetsDateStampAndSaves() {
        Message message = new Message("new message", null);
        Message saved = new Message("new message", LocalDateTime.now());
        when(messageRepository.save(message)).thenReturn(saved);

        Message result = messageService.updateMessage(message);

        assertNotNull(message.getDateStamp(), "Date stamp should be set before saving");
        assertSame(saved, result, "Service should return the value returned by the repository");
    }

    @Test
    public void updateMessage_withExistingMessageUpdatesExistingEntity() {
        Message existingMessage = new Message("old text", LocalDateTime.now());
        existingMessage.setId(5L);
        Message update = new Message("new text", null);
        update.setId(5L);
        when(messageRepository.findById(5L))
                .thenReturn(Optional.of(existingMessage));
        when(messageRepository.save(existingMessage)).thenReturn(existingMessage);

        Message result = messageService.updateMessage(update);

        assertEquals("new text", existingMessage.getMessage(), "Existing message text should be updated");
        assertNotNull(existingMessage.getDateStamp(), "Existing message date stamp should be refreshed");
        assertSame(existingMessage, result, "Service should return the updated existing entity");
    }

    @Test
    public void updateMessage_withUnknownIdThrowsIllegalArgumentException() {
        Message update = new Message("missing", null);
        update.setId(42L);
        when(messageRepository.findById(42L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> messageService.updateMessage(update));
    }

    @Test
    public void updateMessage_withMessageEntityRejectsNull() {
        assertThrows(NullPointerException.class,
                () -> messageService.updateMessage((Message) null));
    }

    @Test
    public void getLastMessage_returnsRepositoryResult() {
        Message latest = new Message("latest", LocalDateTime.now());
        when(messageRepository.findFirstByOrderByDateStampDesc())
                .thenReturn(latest);

        Message result = messageService.getLastMessage();

        assertSame(latest, result, "Service should return the repository's latest message");
    }

    @Test
    public void getMessages_returnsAllMessagesFromRepository() {
        List<Message> messages = Arrays.asList(
                new Message("one", LocalDateTime.now()),
                new Message("two", LocalDateTime.now()));
        when(messageRepository.findAll()).thenReturn(messages);

        Collection<Message> result = messageService.getMessages();

        assertEquals(messages, result, "Service should return all messages from the repository");
    }

    @Test
    public void getMessages_throwsWhenRepositoryReturnsNull() {
        when(messageRepository.findAll()).thenReturn(null);

        assertThrows(IllegalStateException.class,
                () -> messageService.getMessages());
    }
}
