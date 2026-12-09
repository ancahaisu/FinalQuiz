package ro.ScoalaInformala.AncaHaisu;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class DeliveryGroup {
  private final String targetLocation;
  private final int targetDistanceKm;
  private final LocalDate deliveryDate;
  private final List<Package> packageList;
  private final List<Package> packages;

  public DeliveryGroup(
      String targetLocation, int targetDistanceKm, LocalDate deliveryDate, List<Package> packages) {
    this.targetLocation = targetLocation;
    this.targetDistanceKm = targetDistanceKm;
    this.deliveryDate = deliveryDate;
    this.packageList = new ArrayList<>(packages);
    this.packages = Collections.unmodifiableList(packageList);
  }

  public String getTargetLocation() {
    return targetLocation;
  }

  public int getTargetDistanceKm() {
    return targetDistanceKm;
  }

  public LocalDate getDeliveryDate() {
    return deliveryDate;
  }

  public List<Package> getPackages() {
    return packages;
  }

  public int getGroupValue() {
    return packages.stream().mapToInt(Package::getValue).sum();
  }

  public int getGroupRevenue() {
    return targetDistanceKm;
  }

  public void addPackage(Package pkg) {
    if (!pkg.getTargetLocation().equals(targetLocation)
        || !pkg.getDeliveryDate().equals(deliveryDate)
        || pkg.getTargetDistanceKm() != targetDistanceKm) {
      throw new IllegalArgumentException("Package does not belong to this delivery group");
    }
    packageList.add(pkg);
  }
}
