package com.demo.application.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.Test;
import org.junit.experimental.categories.Category;

public class MessageDiffblueTest {
  /**
   * Test {@link Message#Message()}.
   *
   * <p>Method under test: {@link Message#Message()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void Message.<init>()"})
  public void testNewMessage() {
    // Arrange and Act
    Message actualMessage = new Message();

    // Assert
    assertEquals("", actualMessage.getMessage());
    assertNull(actualMessage.getId());
    assertNull(actualMessage.getVersion());
  }

  /**
   * Test {@link Message#Message(String, LocalDateTime)}.
   *
   * <p>Method under test: {@link Message#Message(String, LocalDateTime)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void Message.<init>(String, LocalDateTime)"})
  public void testNewMessage2() {
    // Arrange
    LocalDateTime dateStamp = LocalDate.of(1970, 1, 1).atStartOfDay();

    // Act
    Message actualMessage = new Message("Not all who wander are lost", dateStamp);

    // Assert
    assertEquals("Not all who wander are lost", actualMessage.getMessage());
    assertNull(actualMessage.getId());
    assertNull(actualMessage.getVersion());
    assertSame(dateStamp, actualMessage.getDateStamp());
  }

  /**
   * Test getters and setters.
   *
   * <p>Methods under test:
   *
   * <ul>
   *   <li>{@link Message#setDateStamp(LocalDateTime)}
   *   <li>{@link Message#setMessage(String)}
   *   <li>{@link Message#getDateStamp()}
   *   <li>{@link Message#getMessage()}
   * </ul>
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({
    "LocalDateTime Message.getDateStamp()",
    "String Message.getMessage()",
    "void Message.setDateStamp(LocalDateTime)",
    "void Message.setMessage(String)"
  })
  public void testGettersAndSetters() {
    // Arrange
    Message message = new Message();
    LocalDateTime dateStamp = LocalDate.of(1970, 1, 1).atStartOfDay();

    // Act
    message.setDateStamp(dateStamp);
    message.setMessage("Not all who wander are lost");
    LocalDateTime actualDateStamp = message.getDateStamp();

    // Assert
    assertEquals("Not all who wander are lost", message.getMessage());
    assertSame(dateStamp, actualDateStamp);
  }
}
