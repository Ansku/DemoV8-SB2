package com.demo.application.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import org.junit.jupiter.api.Test;

public class AvailabilityDiffblueTest {
  /**
   * Test {@link Availability#toString()}.
   *
   * <p>Method under test: {@link Availability#toString()}
   */
  @Test
  @ManagedByDiffblue
  @MethodsUnderTest({"java.lang.String Availability.toString()"})
  public void testToString() {
    // Arrange, Act and Assert
    assertEquals("Coming", Availability.valueOf("COMING").toString());
  }
}
