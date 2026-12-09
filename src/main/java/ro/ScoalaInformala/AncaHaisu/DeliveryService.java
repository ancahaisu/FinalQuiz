package ro.ScoalaInformala.AncaHaisu;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public final class DeliveryService {
  private final AtomicLong totalValue = new AtomicLong();
  private final AtomicLong totalRevenue = new AtomicLong();

  public List<DeliveryGroup> groupPackages(List<Package> packages) {
    Map<GroupKey, DeliveryGroup> groups = new LinkedHashMap<>();
    packages.forEach(pkg -> getOrCreateGroup(groups, pkg).addPackage(pkg));
    return new ArrayList<>(groups.values());
  }

  private DeliveryGroup getOrCreateGroup(Map<GroupKey, DeliveryGroup> groups, Package pkg) {
    GroupKey key = new GroupKey(pkg.getTargetLocation(), pkg.getDeliveryDate());
    return groups.computeIfAbsent(
        key,
        ignored ->
            new DeliveryGroup(
                pkg.getTargetLocation(),
                pkg.getTargetDistanceKm(),
                pkg.getDeliveryDate(),
                new ArrayList<>()));
  }

  public void deliverAll(List<DeliveryGroup> groups) throws InterruptedException {
    resetTotals();
    ExecutorService executor = Executors.newFixedThreadPool(Math.max(1, groups.size()));
    DeliveryAction deliveryAction = this::executeDelivery;

    groups.forEach(group -> executor.execute(() -> deliveryAction.deliver(group)));
    awaitDeliveries(executor);
  }

  private void executeDelivery(DeliveryGroup group) {
    printDelivery(group);
    waitForDelivery(group);
    totalValue.addAndGet(group.getGroupValue());
    totalRevenue.addAndGet(group.getGroupRevenue());
  }

  private void printDelivery(DeliveryGroup group) {
    synchronized (System.out) {
      System.out.println("--------------------------------------------------");
      System.out.printf(
          "[Delivering for <%s> and date <%s> in <%d> seconds]%n",
          group.getTargetLocation(), group.getDeliveryDate(), group.getTargetDistanceKm());
      System.out.println("--------------------------------------------------");
    }
  }

  private void waitForDelivery(DeliveryGroup group) {
    try {
      Thread.sleep(TimeUnit.SECONDS.toMillis(group.getTargetDistanceKm()));
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new RuntimeException("Delivery interrupted", e);
    }
  }

  private void awaitDeliveries(ExecutorService executor) throws InterruptedException {
    executor.shutdown();
    if (!executor.awaitTermination(10, TimeUnit.MINUTES)) {
      executor.shutdownNow();
      throw new InterruptedException("Deliveries did not finish in time");
    }
  }

  private void resetTotals() {
    totalValue.set(0);
    totalRevenue.set(0);
  }

  public long getTotalValue() {
    return totalValue.get();
  }

  public long getTotalRevenue() {
    return totalRevenue.get();
  }

  private static final class GroupKey {
    private final String location;
    private final LocalDate date;

    private GroupKey(String location, LocalDate date) {
      this.location = location;
      this.date = date;
    }

    @Override
    public boolean equals(Object other) {
      if (this == other) return true;
      if (!(other instanceof GroupKey)) return false;
      GroupKey key = (GroupKey) other;
      return location.equals(key.location) && date.equals(key.date);
    }

    @Override
    public int hashCode() {
      return Objects.hash(location, date);
    }
  }
}
