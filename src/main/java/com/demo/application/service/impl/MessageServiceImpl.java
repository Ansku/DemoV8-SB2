package com.demo.application.service.impl;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.demo.application.data.Message;
import com.demo.application.repository.MessageRepository;
import com.demo.application.service.MessageService;

/**
 * Service implementation for managing messages.
 */
@Service
public class MessageServiceImpl implements MessageService {
    private static final Logger LOGGER = LoggerFactory
            .getLogger(MessageServiceImpl.class);

    private final MessageRepository messageRepository;

    public MessageServiceImpl(MessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    @Override
    @Transactional
    public Message updateMessage(String message) {
        Objects.requireNonNull(message, "Message cannot be null");
        Message messageEntity = new Message(message, LocalDateTime.now());
        LOGGER.info("message_persisting: messageId=new, messageLength={}",
                message.length());
        return messageRepository.save(messageEntity);
    }

    @Override
    @Transactional
    public Message updateMessage(Message message) {
        Objects.requireNonNull(message,
                "Message to be updated must not be null");
        Long messageId = message.getId();
        String messageIdValue = messageId != null ? String.valueOf(messageId)
                : "new";
        int messageLength = message.getMessage() != null
                ? message.getMessage().length()
                : 0;
        LOGGER.info("message_persisting: messageId={}, messageLength={}",
                messageIdValue, messageLength);
        if (messageId == null) {
            message.setDateStamp(LocalDateTime.now());
            return messageRepository.save(message);
        } else {
            Message existingMessage = messageRepository.findById(messageId)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Message with id " + messageId
                                    + " does not exist"));
            existingMessage.setMessage(message.getMessage());
            existingMessage.setDateStamp(LocalDateTime.now());
            return messageRepository.save(existingMessage);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Message getLastMessage() {
        LOGGER.info("message_fetch_last");
        return messageRepository.findFirstByOrderByDateStampDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Collection<Message> getMessages() {
        LOGGER.info("messages_fetch_all");
        List<Message> result = messageRepository.findAll();
        if (result == null) {
            throw new IllegalStateException(
                    "Messages query returned null, this should not happen");
        }
        return result;
    }
}
