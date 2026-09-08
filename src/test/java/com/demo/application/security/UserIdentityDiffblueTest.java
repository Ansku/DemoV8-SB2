package com.demo.application.security;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import org.junit.Test;
import org.junit.experimental.categories.Category;

public class UserIdentityDiffblueTest {
  /**
   * Test {@link UserIdentity#guest()}.
   *
   * <p>Method under test: {@link UserIdentity#guest()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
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
  @Category(ContributionFromDiffblue.class)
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
  @Category(ContributionFromDiffblue.class)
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
