package com.demo.application.data;

import static org.junit.Assert.assertEquals;
import com.diffblue.cover.annotations.ContributionFromDiffblue;
import com.diffblue.cover.annotations.ManagedByDiffblue;
import com.diffblue.cover.annotations.MethodsUnderTest;
import org.junit.Test;
import org.junit.experimental.categories.Category;

public class AvailabilityDiffblueTest {
  /**
   * Test {@link Availability#toString()}.
   *
   * <p>Method under test: {@link Availability#toString()}
   */
  @Test
  @Category(ContributionFromDiffblue.class)
  @ManagedByDiffblue
  @MethodsUnderTest({"java.lang.String Availability.toString()"})
  public void testToString() {
    // Arrange, Act and Assert
    assertEquals("Coming", Availability.valueOf("COMING").toString());
  }
}
