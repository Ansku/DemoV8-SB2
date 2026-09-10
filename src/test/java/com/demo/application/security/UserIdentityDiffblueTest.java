package com.demo.application.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import org.junit.jupiter.api.Test;

public class UserIdentityDiffblueTest {
  /**
   * Test {@link UserIdentity#guest()}.
   *
   * <p>Method under test: {@link UserIdentity#guest()}
   */
  @Test
  @ManagedByDiffblue
  @MethodsUnderTest({"UserIdentity UserIdentity.guest()"})
  public void testGuest() {
    // Arrange and Act
    UserIdentity actualGuestResult = UserIdentity.guest();

    // Assert
    assertFalse(actualGuestResult.isAuthenticated());
    assertEquals(UserIdentity.GUEST_USER_ID, actualGuestResult.getDisplayName());
    assertEquals(UserIdentity.GUEST_USER_ID, actualGuestResult.getUserId());
  }

  /**
   * Test {@link UserIdentity#authenticated(String, String)}.
   *
   * <p>Method under test: {@link UserIdentity#authenticated(String, String)}
   */
  @Test
  @ManagedByDiffblue
  @MethodsUnderTest({"UserIdentity UserIdentity.authenticated(String, String)"})
  public void testAuthenticated() {
    // Arrange and Act
    UserIdentity actualAuthenticatedResult = UserIdentity.authenticated("42", "Display Name");

    // Assert
    assertEquals("42", actualAuthenticatedResult.getUserId());
    assertEquals("Display Name", actualAuthenticatedResult.getDisplayName());
    assertTrue(actualAuthenticatedResult.isAuthenticated());
  }

  /**
   * Test getters and setters.
   *
   * <p>Methods under test:
   *
   * <ul>
   *   <li>{@link UserIdentity#getDisplayName()}
   *   <li>{@link UserIdentity#getUserId()}
   *   <li>{@link UserIdentity#isAuthenticated()}
   * </ul>
   */
  @Test
  @ManagedByDiffblue
  @MethodsUnderTest({
    "String UserIdentity.getDisplayName()",
    "String UserIdentity.getUserId()",
    "boolean UserIdentity.isAuthenticated()"
  })
  public void testGettersAndSetters() {
    // Arrange
    UserIdentity guestResult = UserIdentity.guest();

    // Act
    String actualDisplayName = guestResult.getDisplayName();
    String actualUserId = guestResult.getUserId();

    // Assert
    assertFalse(guestResult.isAuthenticated());
    assertEquals(UserIdentity.GUEST_USER_ID, actualDisplayName);
    assertEquals(UserIdentity.GUEST_USER_ID, actualUserId);
  }
}
