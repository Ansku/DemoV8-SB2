package com.demo.application.ui.view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import com.demo.application.data.User;
import com.demo.application.data.User.Role;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import org.junit.Test;
import org.junit.experimental.categories.Category;

public class LoginChangeEventDiffblueTest {
  /**
   * Test {@link LoginChangeEvent#LoginChangeEvent(boolean, String, Role)}.
   *
   * <p>Method under test: {@link LoginChangeEvent#LoginChangeEvent(boolean, String, Role)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void LoginChangeEvent.<init>(boolean, String, Role)"})
  public void testNewLoginChangeEvent() {
    // Arrange and Act
    LoginChangeEvent actualLoginChangeEvent = new LoginChangeEvent(true, "janedoe", Role.GUEST);

    // Assert
    assertEquals("janedoe", actualLoginChangeEvent.getUsername());
    assertEquals(Role.GUEST, actualLoginChangeEvent.getRole());
    assertTrue(actualLoginChangeEvent.isLoggedIn());
  }

  /**
   * Test getters and setters.
   *
   * <p>Methods under test:
   *
   * <ul>
   *   <li>{@link LoginChangeEvent#toString()}
   *   <li>{@link LoginChangeEvent#getRole()}
   *   <li>{@link LoginChangeEvent#getUsername()}
   *   <li>{@link LoginChangeEvent#isLoggedIn()}
   * </ul>
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({
    "Role LoginChangeEvent.getRole()",
    "String LoginChangeEvent.getUsername()",
    "boolean LoginChangeEvent.isLoggedIn()",
    "String LoginChangeEvent.toString()"
  })
  public void testGettersAndSetters() {
    // Arrange
    LoginChangeEvent loginChangeEvent = new LoginChangeEvent(true, "janedoe", Role.GUEST);

    // Act
    String actualToStringResult = loginChangeEvent.toString();
    Role actualRole = loginChangeEvent.getRole();
    String actualUsername = loginChangeEvent.getUsername();

    // Assert
    assertEquals(
        "LoginChangeEvent[loggedIn=true, username=janedoe, role=GUEST]", actualToStringResult);
    assertEquals("janedoe", actualUsername);
    assertEquals(Role.GUEST, actualRole);
    assertTrue(loginChangeEvent.isLoggedIn());
  }
}
