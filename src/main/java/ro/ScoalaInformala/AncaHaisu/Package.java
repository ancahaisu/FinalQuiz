package ro.ScoalaInformala.AncaHaisu;

import java.time.LocalDate;

public final class Package {
  private final String targetLocation;
  private final int targetDistanceKm;
  private final int value;
  private final LocalDate deliveryDate;

  public Package(String targetLocation, int targetDistanceKm, int value, LocalDate deliveryDate) {
    if (targetLocation == null || targetLocation.trim().isEmpty()) {
      throw new IllegalArgumentException("Target location cannot be blank");
    }
    if (targetDistanceKm < 0 || value < 0) {
      throw new IllegalArgumentException("Distance and value must be non-negative");
    }
    if (deliveryDate == null) {
      throw new IllegalArgumentException("Delivery date cannot be null");
    }
    this.targetLocation = targetLocation;
    this.targetDistanceKm = targetDistanceKm;
    this.value = value;
    this.deliveryDate = deliveryDate;
  }

  public String getTargetLocation() {
    return targetLocation;
  }

  public int getTargetDistanceKm() {
    return targetDistanceKm;
  }

  public int getValue() {
    return value;
  }

  public LocalDate getDeliveryDate() {
    return deliveryDate;
  }
}
