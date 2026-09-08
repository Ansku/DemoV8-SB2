package com.demo.application.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import com.demo.application.data.User.Role;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import org.junit.Test;
import org.junit.experimental.categories.Category;

public class UserDiffblueTest {
  /**
   * Test getters and setters.
   *
   * <p>Methods under test:
   *
   * <ul>
   *   <li>{@link User#User()}
   *   <li>{@link User#setPasswd(String)}
   *   <li>{@link User#setRole(Role)}
   *   <li>{@link User#setUsername(String)}
   *   <li>{@link User#getPasswd()}
   *   <li>{@link User#getRole()}
   *   <li>{@link User#getUsername()}
   * </ul>
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({
    "void User.<init>()",
    "String User.getPasswd()",
    "Role User.getRole()",
    "String User.getUsername()",
    "void User.setPasswd(String)",
    "void User.setRole(Role)",
    "void User.setUsername(String)"
  })
  public void testGettersAndSetters() {
    // Arrange and Act
    User actualUser = new User();
    actualUser.setPasswd("iloveyou");
    actualUser.setRole(Role.GUEST);
    actualUser.setUsername("janedoe");
    String actualPasswd = actualUser.getPasswd();
    Role actualRole = actualUser.getRole();

    // Assert
    assertEquals("iloveyou", actualPasswd);
    assertEquals("janedoe", actualUser.getUsername());
    assertNull(actualUser.getId());
    assertNull(actualUser.getVersion());
    assertEquals(Role.GUEST, actualRole);
  }

  /**
   * Test {@link User#User(User)}.
   *
   * <p>Method under test: {@link User#User(User)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void User.<init>(User)"})
  public void testNewUser() {
    // Arrange
    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    // Act
    User actualUser = new User(user);

    // Assert
    assertEquals(user, actualUser);
  }

  /**
   * Test {@link User#User(Long, String, String, Role)}.
   *
   * <p>Method under test: {@link User#User(Long, String, String, Role)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void User.<init>(Long, String, String, Role)"})
  public void testNewUser2() {
    // Arrange and Act
    User actualUser = new User(1L, "janedoe", "iloveyou", Role.GUEST);

    // Assert
    assertEquals("iloveyou", actualUser.getPasswd());
    assertEquals("janedoe", actualUser.getUsername());
    assertNull(actualUser.getVersion());
    assertEquals(1L, actualUser.getId().longValue());
    assertEquals(Role.GUEST, actualUser.getRole());
  }
}
