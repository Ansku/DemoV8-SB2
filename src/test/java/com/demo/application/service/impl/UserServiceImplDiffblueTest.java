package com.demo.application.service.impl;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.isA;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import com.demo.application.data.User;
import com.demo.application.data.User.Role;
import com.demo.application.repository.UserRepository;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.PropertySource;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.LdapShaPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@ContextConfiguration(classes = {UserServiceImpl.class, String.class})
@EnableConfigurationProperties
@PropertySource("classpath:application-test.properties")
@RunWith(SpringJUnit4ClassRunner.class)
public class UserServiceImplDiffblueTest {
  @MockBean private PasswordEncoder passwordEncoder;

  @MockBean private UserRepository userRepository;

  @Autowired private UserServiceImpl userServiceImpl;

  /**
   * Test {@link UserServiceImpl#updateUser(User)}.
   *
   * <p>Method under test: {@link UserServiceImpl#updateUser(User)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"User UserServiceImpl.updateUser(User)"})
  public void testUpdateUser() {
    // Arrange
    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    User user2 = new User();
    user2.setId(1L);
    user2.setPasswd("iloveyou");
    user2.setRole(Role.GUEST);
    user2.setUsername("janedoe");
    user2.setVersion(1L);

    UserRepository userRepository = mock(UserRepository.class);
    when(userRepository.findByUsername(Mockito.<String>any())).thenReturn(user);
    when(userRepository.save(Mockito.<User>any())).thenReturn(user2);
    UserServiceImpl userServiceImpl =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "slow");

    User user3 = new User();
    user3.setId(1L);
    user3.setPasswd("iloveyou");
    user3.setRole(Role.GUEST);
    user3.setUsername("janedoe");
    user3.setVersion(1L);

    // Act
    User actualUpdateUserResult = userServiceImpl.updateUser(user3);

    // Assert
    verify(userRepository).findByUsername("janedoe");
    verify(userRepository).save(isA(User.class));
    assertSame(user2, actualUpdateUserResult);
  }

  /**
   * Test {@link UserServiceImpl#updateUser(User)}.
   *
   * <ul>
   *   <li>Given {@link User#User()} Id is one.
   *   <li>Then return {@link User#User()}.
   * </ul>
   *
   * <p>Method under test: {@link UserServiceImpl#updateUser(User)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"User UserServiceImpl.updateUser(User)"})
  public void testUpdateUser_givenUserIdIsOne_thenReturnUser() {
    // Arrange
    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    User user2 = new User();
    user2.setId(1L);
    user2.setPasswd("iloveyou");
    user2.setRole(Role.GUEST);
    user2.setUsername("janedoe");
    user2.setVersion(1L);
    when(userRepository.findByUsername(Mockito.<String>any())).thenReturn(user);
    when(userRepository.save(Mockito.<User>any())).thenReturn(user2);

    User user3 = new User();
    user3.setId(1L);
    user3.setPasswd("iloveyou");
    user3.setRole(Role.GUEST);
    user3.setUsername("janedoe");
    user3.setVersion(1L);

    // Act
    User actualUpdateUserResult = userServiceImpl.updateUser(user3);

    // Assert
    verify(userRepository).findByUsername("janedoe");
    verify(userRepository).save(isA(User.class));
    assertSame(user2, actualUpdateUserResult);
  }

  /**
   * Test {@link UserServiceImpl#updateUser(User)}.
   *
   * <ul>
   *   <li>Given {@link User#User()} Id is two.
   *   <li>Then throw {@link IllegalArgumentException}.
   * </ul>
   *
   * <p>Method under test: {@link UserServiceImpl#updateUser(User)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"User UserServiceImpl.updateUser(User)"})
  public void testUpdateUser_givenUserIdIsTwo_thenThrowIllegalArgumentException() {
    // Arrange
    User user = new User();
    user.setId(2L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);
    when(userRepository.findByUsername(Mockito.<String>any())).thenReturn(user);

    User user2 = new User();
    user2.setId(1L);
    user2.setPasswd("iloveyou");
    user2.setRole(Role.GUEST);
    user2.setUsername("janedoe");
    user2.setVersion(1L);

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> userServiceImpl.updateUser(user2));
    verify(userRepository).findByUsername("janedoe");
  }

  /**
   * Test {@link UserServiceImpl#updateUser(User)}.
   *
   * <ul>
   *   <li>Given {@link UserRepository} {@link UserRepository#findByUsername(String)} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link UserServiceImpl#updateUser(User)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"User UserServiceImpl.updateUser(User)"})
  public void testUpdateUser_givenUserRepositoryFindByUsernameThrowIllegalArgumentException() {
    // Arrange
    when(userRepository.findByUsername(Mockito.<String>any()))
        .thenThrow(new IllegalArgumentException());

    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> userServiceImpl.updateUser(user));
    verify(userRepository).findByUsername("janedoe");
  }

  /**
   * Test {@link UserServiceImpl#findByUsername(String)}.
   *
   * <p>Method under test: {@link UserServiceImpl#findByUsername(String)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Optional UserServiceImpl.findByUsername(String)"})
  public void testFindByUsername() {
    // Arrange
    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    UserRepository userRepository = mock(UserRepository.class);
    when(userRepository.findByUsername(Mockito.<String>any())).thenReturn(user);
    UserServiceImpl userServiceImpl =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "slow");

    // Act
    Optional<User> actualFindByUsernameResult = userServiceImpl.findByUsername("janedoe");

    // Assert
    verify(userRepository).findByUsername("janedoe");
    assertTrue(actualFindByUsernameResult.isPresent());
    assertSame(user, actualFindByUsernameResult.get());
  }

  /**
   * Test {@link UserServiceImpl#findByUsername(String)}.
   *
   * <ul>
   *   <li>Given {@link User#User()} Id is one.
   *   <li>When {@code janedoe}.
   *   <li>Then return Present.
   * </ul>
   *
   * <p>Method under test: {@link UserServiceImpl#findByUsername(String)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Optional UserServiceImpl.findByUsername(String)"})
  public void testFindByUsername_givenUserIdIsOne_whenJanedoe_thenReturnPresent() {
    // Arrange
    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);
    when(userRepository.findByUsername(Mockito.<String>any())).thenReturn(user);

    // Act
    Optional<User> actualFindByUsernameResult = userServiceImpl.findByUsername("janedoe");

    // Assert
    verify(userRepository).findByUsername("janedoe");
    assertTrue(actualFindByUsernameResult.isPresent());
    assertSame(user, actualFindByUsernameResult.get());
  }

  /**
   * Test {@link UserServiceImpl#findByUsername(String)}.
   *
   * <ul>
   *   <li>Then throw {@link IllegalArgumentException}.
   * </ul>
   *
   * <p>Method under test: {@link UserServiceImpl#findByUsername(String)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"Optional UserServiceImpl.findByUsername(String)"})
  public void testFindByUsername_thenThrowIllegalArgumentException() {
    // Arrange
    when(userRepository.findByUsername(Mockito.<String>any()))
        .thenThrow(new IllegalArgumentException());

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> userServiceImpl.findByUsername("janedoe"));
    verify(userRepository).findByUsername("janedoe");
  }

  /**
   * Test {@link UserServiceImpl#getUserById(Long)}.
   *
   * <p>Method under test: {@link UserServiceImpl#getUserById(Long)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"User UserServiceImpl.getUserById(Long)"})
  public void testGetUserById() {
    // Arrange
    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);
    Optional<User> ofResult = Optional.of(user);

    UserRepository userRepository = mock(UserRepository.class);
    when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);
    UserServiceImpl userServiceImpl =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "slow");

    // Act
    User actualUserById = userServiceImpl.getUserById(1L);

    // Assert
    verify(userRepository).findById(1L);
    assertSame(user, actualUserById);
  }

  /**
   * Test {@link UserServiceImpl#getUserById(Long)}.
   *
   * <ul>
   *   <li>Given {@link User#User()} Id is one.
   *   <li>Then return {@link User#User()}.
   * </ul>
   *
   * <p>Method under test: {@link UserServiceImpl#getUserById(Long)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"User UserServiceImpl.getUserById(Long)"})
  public void testGetUserById_givenUserIdIsOne_thenReturnUser() {
    // Arrange
    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);
    Optional<User> ofResult = Optional.of(user);
    when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    // Act
    User actualUserById = userServiceImpl.getUserById(1L);

    // Assert
    verify(userRepository).findById(1L);
    assertSame(user, actualUserById);
  }

  /**
   * Test {@link UserServiceImpl#getUserById(Long)}.
   *
   * <ul>
   *   <li>Then throw {@link IllegalArgumentException}.
   * </ul>
   *
   * <p>Method under test: {@link UserServiceImpl#getUserById(Long)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"User UserServiceImpl.getUserById(Long)"})
  public void testGetUserById_thenThrowIllegalArgumentException() {
    // Arrange
    when(userRepository.findById(Mockito.<Long>any())).thenThrow(new IllegalArgumentException());

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> userServiceImpl.getUserById(1L));
    verify(userRepository).findById(1L);
  }

  /**
   * Test {@link UserServiceImpl#removeUser(Long)}.
   *
   * <p>Method under test: {@link UserServiceImpl#removeUser(Long)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void UserServiceImpl.removeUser(Long)"})
  public void testRemoveUser() {
    // Arrange
    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);
    Optional<User> ofResult = Optional.of(user);

    UserRepository userRepository = mock(UserRepository.class);
    doNothing().when(userRepository).delete(Mockito.<User>any());
    when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);
    UserServiceImpl userServiceImpl =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "slow");

    // Act
    userServiceImpl.removeUser(1L);

    // Assert
    verify(userRepository).delete(isA(User.class));
    verify(userRepository).findById(1L);
  }

  /**
   * Test {@link UserServiceImpl#removeUser(Long)}.
   *
   * <ul>
   *   <li>Given {@link User#User()} Id is one.
   *   <li>When one.
   *   <li>Then calls {@link UserRepository#delete(Object)}.
   * </ul>
   *
   * <p>Method under test: {@link UserServiceImpl#removeUser(Long)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void UserServiceImpl.removeUser(Long)"})
  public void testRemoveUser_givenUserIdIsOne_whenOne_thenCallsDelete() {
    // Arrange
    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);
    Optional<User> ofResult = Optional.of(user);
    doNothing().when(userRepository).delete(Mockito.<User>any());
    when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    // Act
    userServiceImpl.removeUser(1L);

    // Assert
    verify(userRepository).delete(isA(User.class));
    verify(userRepository).findById(1L);
  }

  /**
   * Test {@link UserServiceImpl#removeUser(Long)}.
   *
   * <ul>
   *   <li>Given {@link UserRepository} {@link UserRepository#delete(Object)} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link UserServiceImpl#removeUser(Long)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void UserServiceImpl.removeUser(Long)"})
  public void testRemoveUser_givenUserRepositoryDeleteThrowIllegalArgumentException() {
    // Arrange
    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);
    Optional<User> ofResult = Optional.of(user);
    doThrow(new IllegalArgumentException()).when(userRepository).delete(Mockito.<User>any());
    when(userRepository.findById(Mockito.<Long>any())).thenReturn(ofResult);

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> userServiceImpl.removeUser(1L));
    verify(userRepository).delete(isA(User.class));
    verify(userRepository).findById(1L);
  }

  /**
   * Test {@link UserServiceImpl#removeUser(Long)}.
   *
   * <ul>
   *   <li>Given {@link UserRepository} {@link UserRepository#findById(Object)} return empty.
   * </ul>
   *
   * <p>Method under test: {@link UserServiceImpl#removeUser(Long)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void UserServiceImpl.removeUser(Long)"})
  public void testRemoveUser_givenUserRepositoryFindByIdReturnEmpty() {
    // Arrange
    Optional<User> emptyResult = Optional.empty();
    when(userRepository.findById(Mockito.<Long>any())).thenReturn(emptyResult);

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> userServiceImpl.removeUser(1L));
    verify(userRepository).findById(1L);
  }

  /**
   * Test {@link UserServiceImpl#removeUser(Long)}.
   *
   * <ul>
   *   <li>Given {@link UserRepository} {@link UserRepository#findById(Object)} throw {@link
   *       IllegalArgumentException#IllegalArgumentException()}.
   * </ul>
   *
   * <p>Method under test: {@link UserServiceImpl#removeUser(Long)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"void UserServiceImpl.removeUser(Long)"})
  public void testRemoveUser_givenUserRepositoryFindByIdThrowIllegalArgumentException() {
    // Arrange
    when(userRepository.findById(Mockito.<Long>any())).thenThrow(new IllegalArgumentException());

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> userServiceImpl.removeUser(1L));
    verify(userRepository).findById(1L);
  }

  /**
   * Test {@link UserServiceImpl#getAllUsers()}.
   *
   * <p>Method under test: {@link UserServiceImpl#getAllUsers()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"List UserServiceImpl.getAllUsers()"})
  public void testGetAllUsers() {
    // Arrange
    UserRepository userRepository = mock(UserRepository.class);
    when(userRepository.findAll()).thenReturn(new ArrayList<>());
    UserServiceImpl userServiceImpl =
        new UserServiceImpl(
            userRepository, Argon2PasswordEncoder.defaultsForSpringSecurity_v5_2(), "slow");

    // Act
    List<User> actualAllUsers = userServiceImpl.getAllUsers();

    // Assert
    verify(userRepository).findAll();
    assertTrue(actualAllUsers.isEmpty());
  }

  /**
   * Test {@link UserServiceImpl#getAllUsers()}.
   *
   * <ul>
   *   <li>Given {@link UserRepository} {@link UserRepository#findAll()} return {@link
   *       ArrayList#ArrayList()}.
   *   <li>Then return Empty.
   * </ul>
   *
   * <p>Method under test: {@link UserServiceImpl#getAllUsers()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"List UserServiceImpl.getAllUsers()"})
  public void testGetAllUsers_givenUserRepositoryFindAllReturnArrayList_thenReturnEmpty() {
    // Arrange
    when(userRepository.findAll()).thenReturn(new ArrayList<>());

    // Act
    List<User> actualAllUsers = userServiceImpl.getAllUsers();

    // Assert
    verify(userRepository).findAll();
    assertTrue(actualAllUsers.isEmpty());
  }

  /**
   * Test {@link UserServiceImpl#getAllUsers()}.
   *
   * <ul>
   *   <li>Then throw {@link IllegalArgumentException}.
   * </ul>
   *
   * <p>Method under test: {@link UserServiceImpl#getAllUsers()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"List UserServiceImpl.getAllUsers()"})
  public void testGetAllUsers_thenThrowIllegalArgumentException() {
    // Arrange
    when(userRepository.findAll()).thenThrow(new IllegalArgumentException());

    // Act and Assert
    assertThrows(IllegalArgumentException.class, () -> userServiceImpl.getAllUsers());
    verify(userRepository).findAll();
  }

  /**
   * Test {@link UserServiceImpl#encodePassword(String)}.
   *
   * <p>Method under test: {@link UserServiceImpl#encodePassword(String)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"String UserServiceImpl.encodePassword(String)"})
  public void testEncodePassword() {
    // Arrange, Act and Assert
    assertNull(userServiceImpl.encodePassword("iloveyou"));
  }

  /**
   * Test {@link UserServiceImpl#verifyPassword(String, User)}.
   *
   * <ul>
   *   <li>Given empty string.
   *   <li>When {@link User#User()} Passwd is empty string.
   *   <li>Then return {@code false}.
   * </ul>
   *
   * <p>Method under test: {@link UserServiceImpl#verifyPassword(String, User)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"boolean UserServiceImpl.verifyPassword(String, User)"})
  public void testVerifyPassword_givenEmptyString_whenUserPasswdIsEmptyString_thenReturnFalse() {
    // Arrange
    User user = new User();
    user.setId(1L);
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);
    user.setPasswd("");

    // Act and Assert
    assertFalse(userServiceImpl.verifyPassword("iloveyou", user));
  }

  /**
   * Test {@link UserServiceImpl#verifyPassword(String, User)}.
   *
   * <ul>
   *   <li>Given {@code iloveyou}.
   *   <li>When {@link User#User()} Passwd is {@code iloveyou}.
   *   <li>Then return {@code false}.
   * </ul>
   *
   * <p>Method under test: {@link UserServiceImpl#verifyPassword(String, User)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"boolean UserServiceImpl.verifyPassword(String, User)"})
  public void testVerifyPassword_givenIloveyou_whenUserPasswdIsIloveyou_thenReturnFalse() {
    // Arrange
    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    // Act and Assert
    assertFalse(userServiceImpl.verifyPassword("iloveyou", user));
  }

  /**
   * Test {@link UserServiceImpl#verifyPassword(String, User)}.
   *
   * <ul>
   *   <li>Given {@code null}.
   *   <li>When {@link User#User()} Passwd is {@code null}.
   *   <li>Then return {@code false}.
   * </ul>
   *
   * <p>Method under test: {@link UserServiceImpl#verifyPassword(String, User)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"boolean UserServiceImpl.verifyPassword(String, User)"})
  public void testVerifyPassword_givenNull_whenUserPasswdIsNull_thenReturnFalse() {
    // Arrange
    User user = new User();
    user.setId(1L);
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);
    user.setPasswd(null);

    // Act and Assert
    assertFalse(userServiceImpl.verifyPassword("iloveyou", user));
  }

  /**
   * Test {@link UserServiceImpl#verifyPassword(String, User)}.
   *
   * <ul>
   *   <li>Then return {@code true}.
   * </ul>
   *
   * <p>Method under test: {@link UserServiceImpl#verifyPassword(String, User)}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"boolean UserServiceImpl.verifyPassword(String, User)"})
  public void testVerifyPassword_thenReturnTrue() {
    // Arrange
    UserRepository userRepository = mock(UserRepository.class);
    UserServiceImpl userServiceImpl =
        new UserServiceImpl(userRepository, new LdapShaPasswordEncoder(), "Backend Mode");

    User user = new User();
    user.setId(1L);
    user.setPasswd("iloveyou");
    user.setRole(Role.GUEST);
    user.setUsername("janedoe");
    user.setVersion(1L);

    // Act and Assert
    assertTrue(userServiceImpl.verifyPassword("iloveyou", user));
  }
}
