package ro.ScoalaInformala.AncaHaisu;

import java.util.List;

public final class Main {
  public static void main(String[] args) throws Exception {
    PackageLoader loader = new PackageLoader();
    List<Package> packages = loader.load("packages.csv");

    DeliveryService deliveryService = new DeliveryService();
    List<DeliveryGroup> groups = deliveryService.groupPackages(packages);
    deliveryService.deliverAll(groups);
    printStatistics(deliveryService);
  }

  private static void printStatistics(DeliveryService deliveryService) {
    System.out.println("Let's see some statistics about the deliveries:");
    System.out.println(
        "Total value of all delivered packages: " + deliveryService.getTotalValue() + " packages");
    System.out.println("Total revenue: " + deliveryService.getTotalRevenue() + " lei");
  }
}
