package ro.ScoalaInformala.AncaHaisu;

import org.junit.Test;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class DeliveryTest {
  @Test
  public void loadsAllTestPackages() throws Exception {
    List<Package> packages = new PackageLoader().load("packages.csv");
    assertEquals(27, packages.size());
  }

  @Test
  public void packageGettersReturnConstructorValues() {
    LocalDate date = LocalDate.parse("2017-09-01");
    Package pkg = new Package("Apahida", 15, 100, date);

    assertEquals("Apahida", pkg.getTargetLocation());
    assertEquals(15, pkg.getTargetDistanceKm());
    assertEquals(100, pkg.getValue());
    assertEquals(date, pkg.getDeliveryDate());
  }

  @Test
  public void packageConstructorRejectsInvalidValues() {
    LocalDate date = LocalDate.parse("2017-09-01");
    assertInvalid(() -> new Package("", 15, 100, date));
    assertInvalid(() -> new Package("Apahida", -1, 100, date));
    assertInvalid(() -> new Package("Apahida", 15, -1, date));
    assertInvalid(() -> new Package("Apahida", 15, 100, null));
  }

  @Test
  public void loaderRejectsMissingClasspathResource() {
    try {
      new PackageLoader().load("missing.csv");
      fail("Expected IOException");
    } catch (IOException expected) {
      assertTrue(expected.getMessage().contains("missing.csv"));
    }
  }

  @Test
  public void groupGettersAndCalculationsWork() {
    LocalDate date = LocalDate.parse("2017-09-01");
    Package first = new Package("Apahida", 15, 100, date);
    Package second = new Package("Apahida", 15, 150, date);
    DeliveryGroup group =
        new DeliveryGroup("Apahida", 15, date, new ArrayList<>(Arrays.asList(first, second)));

    assertEquals("Apahida", group.getTargetLocation());
    assertEquals(15, group.getTargetDistanceKm());
    assertEquals(date, group.getDeliveryDate());
    assertEquals(250, group.getGroupValue());
    assertEquals(15, group.getGroupRevenue());
    assertEquals(2, group.getPackages().size());
  }

  @Test
  public void addPackageRejectsPackageFromAnotherGroup() {
    LocalDate date = LocalDate.parse("2017-09-01");
    DeliveryGroup group = new DeliveryGroup("Apahida", 15, date, new ArrayList<>());

    try {
      group.addPackage(new Package("Turda", 29, 100, date));
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException expected) {
      assertTrue(expected.getMessage().contains("does not belong"));
    }
  }

  @Test
  public void addPackageAddsMatchingPackage() {
    LocalDate date = LocalDate.parse("2017-09-01");
    DeliveryGroup group = new DeliveryGroup("Apahida", 15, date, new ArrayList<>());

    group.addPackage(new Package("Apahida", 15, 100, date));

    assertEquals(1, group.getPackages().size());
    assertEquals(100, group.getGroupValue());
  }

  @Test
  public void groupsPackagesByLocationAndDate() throws Exception {
    List<Package> packages = new PackageLoader().load("packages.csv");
    List<DeliveryGroup> groups = new DeliveryService().groupPackages(packages);

    assertEquals(9, groups.size());
    assertEquals(
        749,
        groups.stream()
            .filter(
                g ->
                    g.getTargetLocation().equals("Floresti")
                        && g.getDeliveryDate().toString().equals("2017-09-01"))
            .findFirst()
            .orElseThrow(IllegalStateException::new)
            .getGroupValue());
  }

  @Test
  public void emptyPackageListCreatesNoGroupsAndHasZeroTotals() {
    DeliveryService service = new DeliveryService();

    assertTrue(service.groupPackages(Collections.emptyList()).isEmpty());
    assertEquals(0L, service.getTotalValue());
    assertEquals(0L, service.getTotalRevenue());
  }

  @Test
  public void computesExpectedTotals() throws Exception {
    List<Package> packages = new PackageLoader().load("packages.csv");
    DeliveryService service = new DeliveryService();
    List<DeliveryGroup> groups = service.groupPackages(packages);

    long value = groups.stream().mapToLong(DeliveryGroup::getGroupValue).sum();
    long revenue = groups.stream().mapToLong(DeliveryGroup::getGroupRevenue).sum();

    assertEquals(7481L, value);
    assertEquals(153L, revenue);
  }

  @Test
  public void deliveryActionLambdaExecutesForGroup() {
    LocalDate date = LocalDate.parse("2017-09-01");
    DeliveryGroup group =
        new DeliveryGroup(
            "TestLocation",
            0,
            date,
            Collections.singletonList(new Package("TestLocation", 0, 100, date)));
    final boolean[] executed = {false};

    DeliveryAction action = deliveredGroup -> executed[0] = deliveredGroup == group;
    action.deliver(group);

    assertTrue(executed[0]);
  }

  @Test
  public void deliverAllUpdatesTotalsForEveryCompletedGroup() throws Exception {
    LocalDate date = LocalDate.parse("2017-09-01");
    DeliveryGroup group =
        new DeliveryGroup(
            "TestLocation",
            0,
            date,
            Arrays.asList(
                new Package("TestLocation", 0, 120, date),
                new Package("TestLocation", 0, 80, date)));
    DeliveryService service = new DeliveryService();

    service.deliverAll(Collections.singletonList(group));

    assertEquals(200L, service.getTotalValue());
    assertEquals(0L, service.getTotalRevenue());
  }

  private static void assertInvalid(Runnable action) {
    try {
      action.run();
      fail("Expected IllegalArgumentException");
    } catch (IllegalArgumentException expected) {
      // Expected validation failure.
    }
  }
}
