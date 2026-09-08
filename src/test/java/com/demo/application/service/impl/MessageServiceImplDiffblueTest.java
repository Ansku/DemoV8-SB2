package com.demo.application.service.impl;

import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.demo.application.data.Message;
import com.demo.application.repository.MessageRepository;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@ContextConfiguration(classes = {MessageServiceImpl.class})
@RunWith(SpringJUnit4ClassRunner.class)
public class MessageServiceImplDiffblueTest {
  @MockBean private MessageRepository messageRepository;

  @Autowired private MessageServiceImpl messageServiceImpl;

  /**
   * Test {@link MessageServiceImpl#updateMessage(Message)} with {@code Message}.
   *
   * <p>Method under test: {@link MessageServiceImpl#updateMessage(Message)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Message MessageServiceImpl.updateMessage(Message)"})
  public void testUpdateMessageWithMessage() {
    // Arrange
    when(messageRepository.findById(Mockito.<Long>any())).thenThrow(new IllegalStateException());

    Message message = new Message();
    message.setDateStamp(LocalDate.of(1970, 1, 1).atStartOfDay());
    message.setId(1L);
    message.setMessage("Not all who wander are lost");
    message.setVersion(1L);

    // Act and Assert
    assertThrows(IllegalStateException.class, () -> messageServiceImpl.updateMessage(message));
    verify(messageRepository).findById(1L);
  }

  /**
   * Test {@link MessageServiceImpl#updateMessage(Message)} with {@code Message}.
   *
   * <p>Method under test: {@link MessageServiceImpl#updateMessage(Message)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Message MessageServiceImpl.updateMessage(Message)"})
  public void testUpdateMessageWithMessage2() {
    // Arrange
    Message message = new Message();
    message.setDateStamp(LocalDate.of(1970, 1, 1).atStartOfDay());
    message.setId(1L);
    message.setMessage("Not all who wander are lost");
    message.setVersion(1L);
    Optional<Message> ofResult = Optional.of(message);
    when(messageRepository.save(Mockito.<Message>any())).thenThrow(new IllegalStateException());
    when(messageRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    Message message2 = new Message();
    message2.setDateStamp(LocalDate.of(1970, 1, 1).atStartOfDay());
    message2.setId(1L);
    message2.setMessage("Not all who wander are lost");
    message2.setVersion(1L);

    // Act and Assert
    assertThrows(IllegalStateException.class, () -> messageServiceImpl.updateMessage(message2));
    verify(messageRepository).findById(1L);
    verify(messageRepository).save(isA(Message.class));
  }

  /**
   * Test {@link MessageServiceImpl#updateMessage(Message)} with {@code Message}.
   *
   * <p>Method under test: {@link MessageServiceImpl#updateMessage(Message)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Message MessageServiceImpl.updateMessage(Message)"})
  public void testUpdateMessageWithMessage3() {
    // Arrange
    when(messageRepository.save(Mockito.<Message>any())).thenThrow(new IllegalStateException());

    Message message = new Message();
    message.setDateStamp(LocalDate.of(1970, 1, 1).atStartOfDay());
    message.setId(null);
    message.setMessage("Not all who wander are lost");
    message.setVersion(1L);

    // Act and Assert
    assertThrows(IllegalStateException.class, () -> messageServiceImpl.updateMessage(message));
    verify(messageRepository).save(isA(Message.class));
  }

  /**
   * Test {@link MessageServiceImpl#updateMessage(Message)} with {@code Message}.
   *
   * <ul>
   *   <li>Given {@link MessageServiceImpl#MessageServiceImpl(MessageRepository)} with {@link
   *       MessageRepository}.
   * </ul>
   *
   * <p>Method under test: {@link MessageServiceImpl#updateMessage(Message)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Message MessageServiceImpl.updateMessage(Message)"})
  public void testUpdateMessageWithMessage_givenMessageServiceImplWithMessageRepository() {
    // Arrange
    MessageRepository messageRepository = mock(MessageRepository.class);
    when(messageRepository.findById(Mockito.<Long>any())).thenThrow(new IllegalStateException());
    MessageServiceImpl messageServiceImpl = new MessageServiceImpl(messageRepository);

    Message message = new Message();
    message.setDateStamp(LocalDate.of(1970, 1, 1).atStartOfDay());
    message.setVersion(1L);
    message.setId(1L);
    message.setMessage(null);

    // Act and Assert
    assertThrows(IllegalStateException.class, () -> messageServiceImpl.updateMessage(message));
    verify(messageRepository).findById(1L);
  }

  /**
   * Test {@link MessageServiceImpl#updateMessage(Message)} with {@code Message}.
   *
   * <ul>
   *   <li>Then return {@link Message#Message()}.
   * </ul>
   *
   * <p>Method under test: {@link MessageServiceImpl#updateMessage(Message)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Message MessageServiceImpl.updateMessage(Message)"})
  public void testUpdateMessageWithMessage_thenReturnMessage() {
    // Arrange
    Message message = new Message();
    message.setDateStamp(LocalDate.of(1970, 1, 1).atStartOfDay());
    message.setId(1L);
    message.setMessage("Not all who wander are lost");
    message.setVersion(1L);
    Optional<Message> ofResult = Optional.of(message);

    Message message2 = new Message();
    message2.setDateStamp(LocalDate.of(1970, 1, 1).atStartOfDay());
    message2.setId(1L);
    message2.setMessage("Not all who wander are lost");
    message2.setVersion(1L);
    when(messageRepository.save(Mockito.<Message>any())).thenReturn(message2);
    when(messageRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    Message message3 = new Message();
    message3.setDateStamp(LocalDate.of(1970, 1, 1).atStartOfDay());
    message3.setId(1L);
    message3.setMessage("Not all who wander are lost");
    message3.setVersion(1L);

    // Act
    Message actualUpdateMessageResult = messageServiceImpl.updateMessage(message3);

    // Assert
    verify(messageRepository).findById(1L);
    verify(messageRepository).save(isA(Message.class));
    assertSame(message2, actualUpdateMessageResult);
  }

  /**
   * Test {@link MessageServiceImpl#updateMessage(Message)} with {@code Message}.
   *
   * <ul>
   *   <li>Then throw {@link IllegalArgumentException}.
   * </ul>
   *
   * <p>Method under test: {@link MessageServiceImpl#updateMessage(Message)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Message MessageServiceImpl.updateMessage(Message)"})
  public void testUpdateMessageWithMessage_thenThrowIllegalArgumentException() {
    // Arrange
    Optional<Message> emptyResult = Optional.empty();
    when(messageRepository.findById(Mockito.<Long>any())).thenReturn(emptyResult);

    Message message = new Message();
    message.setDateStamp(LocalDate.of(1970, 1, 1).atStartOfDay());
    message.setId(1L);
    message.setMessage("Not all who wander are lost");
    message.setVersion(1L);

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> messageServiceImpl.updateMessage(message));
    verify(messageRepository).findById(1L);
  }

  /**
   * Test {@link MessageServiceImpl#updateMessage(Message)} with {@code Message}.
   *
   * <ul>
   *   <li>When {@link Message#Message()} Id is {@code null}.
   *   <li>Then return {@link Message#Message()}.
   * </ul>
   *
   * <p>Method under test: {@link MessageServiceImpl#updateMessage(Message)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Message MessageServiceImpl.updateMessage(Message)"})
  public void testUpdateMessageWithMessage_whenMessageIdIsNull_thenReturnMessage() {
    // Arrange
    Message message = new Message();
    message.setDateStamp(LocalDate.of(1970, 1, 1).atStartOfDay());
    message.setId(1L);
    message.setMessage("Not all who wander are lost");
    message.setVersion(1L);
    when(messageRepository.save(Mockito.<Message>any())).thenReturn(message);

    Message message2 = new Message();
    message2.setDateStamp(LocalDate.of(1970, 1, 1).atStartOfDay());
    message2.setId(null);
    message2.setMessage("Not all who wander are lost");
    message2.setVersion(1L);

    // Act
    Message actualUpdateMessageResult = messageServiceImpl.updateMessage(message2);

    // Assert
    verify(messageRepository).save(isA(Message.class));
    assertSame(message, actualUpdateMessageResult);
  }

  /**
   * Test {@link MessageServiceImpl#updateMessage(String)} with {@code String}.
   *
   * <ul>
   *   <li>Then return {@link Message#Message()}.
   * </ul>
   *
   * <p>Method under test: {@link MessageServiceImpl#updateMessage(String)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Message MessageServiceImpl.updateMessage(String)"})
  public void testUpdateMessageWithString_thenReturnMessage() {
    // Arrange
    Message message = new Message();
    message.setDateStamp(LocalDate.of(1970, 1, 1).atStartOfDay());
    message.setId(1L);
    message.setMessage("Not all who wander are lost");
    message.setVersion(1L);
    when(messageRepository.save(Mockito.<Message>any())).thenReturn(message);

    // Act
    Message actualUpdateMessageResult =
        messageServiceImpl.updateMessage("Not all who wander are lost");

    // Assert
    verify(messageRepository).save(isA(Message.class));
    assertSame(message, actualUpdateMessageResult);
  }

  /**
   * Test {@link MessageServiceImpl#updateMessage(String)} with {@code String}.
   *
   * <ul>
   *   <li>Then throw {@link IllegalStateException}.
   * </ul>
   *
   * <p>Method under test: {@link MessageServiceImpl#updateMessage(String)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Message MessageServiceImpl.updateMessage(String)"})
  public void testUpdateMessageWithString_thenThrowIllegalStateException() {
    // Arrange
    when(messageRepository.save(Mockito.<Message>any())).thenThrow(new IllegalStateException());

    // Act and Assert
    assertThrows(
        IllegalStateException.class,
        () -> messageServiceImpl.updateMessage("Not all who wander are lost"));
    verify(messageRepository).save(isA(Message.class));
  }

  /**
   * Test {@link MessageServiceImpl#getLastMessage()}.
   *
   * <ul>
   *   <li>Then return {@link Message#Message()}.
   * </ul>
   *
   * <p>Method under test: {@link MessageServiceImpl#getLastMessage()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Message MessageServiceImpl.getLastMessage()"})
  public void testGetLastMessage_thenReturnMessage() {
    // Arrange
    Message message = new Message();
    message.setDateStamp(LocalDate.of(1970, 1, 1).atStartOfDay());
    message.setId(1L);
    message.setMessage("Not all who wander are lost");
    message.setVersion(1L);
    when(messageRepository.findFirstByOrderByDateStampDesc()).thenReturn(message);

    // Act
    Message actualLastMessage = messageServiceImpl.getLastMessage();

    // Assert
    verify(messageRepository).findFirstByOrderByDateStampDesc();
    assertSame(message, actualLastMessage);
  }

  /**
   * Test {@link MessageServiceImpl#getLastMessage()}.
   *
   * <ul>
   *   <li>Then throw {@link IllegalStateException}.
   * </ul>
   *
   * <p>Method under test: {@link MessageServiceImpl#getLastMessage()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Message MessageServiceImpl.getLastMessage()"})
  public void testGetLastMessage_thenThrowIllegalStateException() {
    // Arrange
    when(messageRepository.findFirstByOrderByDateStampDesc())
        .thenThrow(new IllegalStateException());

    // Act and Assert
    assertThrows(IllegalStateException.class, () -> messageServiceImpl.getLastMessage());
    verify(messageRepository).findFirstByOrderByDateStampDesc();
  }

  /**
   * Test {@link MessageServiceImpl#getMessages()}.
   *
   * <ul>
   *   <li>Given {@link MessageRepository} {@link MessageRepository#findAll()} return {@link
   *       ArrayList#ArrayList()}.
   *   <li>Then return {@link List}.
   * </ul>
   *
   * <p>Method under test: {@link MessageServiceImpl#getMessages()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Collection MessageServiceImpl.getMessages()"})
  public void testGetMessages_givenMessageRepositoryFindAllReturnArrayList_thenReturnList() {
    // Arrange
    ArrayList<Message> messageList = new ArrayList<>();
    when(messageRepository.findAll()).thenReturn(messageList);

    // Act
    Collection<Message> actualMessages = messageServiceImpl.getMessages();

    // Assert
    verify(messageRepository).findAll();
    assertTrue(actualMessages instanceof List);
    assertTrue(actualMessages.isEmpty());
    assertSame(messageList, actualMessages);
  }

  /**
   * Test {@link MessageServiceImpl#getMessages()}.
   *
   * <ul>
   *   <li>Then throw {@link IllegalStateException}.
   * </ul>
   *
   * <p>Method under test: {@link MessageServiceImpl#getMessages()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Collection MessageServiceImpl.getMessages()"})
  public void testGetMessages_thenThrowIllegalStateException() {
    // Arrange
    when(messageRepository.findAll()).thenThrow(new IllegalStateException());

    // Act and Assert
    assertThrows(IllegalStateException.class, () -> messageServiceImpl.getMessages());
    verify(messageRepository).findAll();
  }
}
