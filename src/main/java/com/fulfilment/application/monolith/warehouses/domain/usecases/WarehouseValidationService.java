package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import java.util.List;

@ApplicationScoped
public class WarehouseValidationService {

  @Inject WarehouseStore warehouseStore;
  @Inject LocationResolver locationResolver;

  public void assertBusinessUnitCodeIsUnique(String businessUnitCode) {
    if (warehouseStore.findByBusinessUnitCode(businessUnitCode) != null) {
      throw new WebApplicationException(
          "Business unit code '" + businessUnitCode + "' already exists.", 422);
    }
  }

  public Location assertLocationExists(String locationIdentifier) {
    Location location = locationResolver.resolveByIdentifier(locationIdentifier);
    if (location == null) {
      throw new WebApplicationException(
          "Location '" + locationIdentifier + "' does not exist.", 422);
    }
    return location;
  }

  public void assertMaxWarehousesNotReached(Location location, List<Warehouse> activeAtLocation, String excludeCode) {
    long count = activeAtLocation.stream()
            .filter(w -> excludeCode == null || !excludeCode.equals(w.businessUnitCode))
            .count();
    if (count >= location.maxNumberOfWarehouses) {
      throw new WebApplicationException(
          "Maximum number of warehouses ("
              + location.maxNumberOfWarehouses
              + ") already reached at location '"
              + location.identification
              + "'.",
          422);
    }
  }

  public void assertCapacityWithinLocationLimit(
      Location location,
      List<Warehouse> activeAtLocation,
      int newCapacity,
      String excludeCode) {
    int existingTotal =
        activeAtLocation.stream()
            .filter(w -> excludeCode == null || !excludeCode.equals(w.businessUnitCode))
            .mapToInt(w -> w.capacity)
            .sum();
    if (existingTotal + newCapacity > location.maxCapacity) {
      throw new WebApplicationException(
          "Aggregate warehouse capacity would exceed the maximum ("
              + location.maxCapacity
              + ") for location '"
              + location.identification
              + "'.",
          422);
    }
  }

  public void assertCapacityCanHandleStock(int capacity, int stock) {
    if (stock > capacity) {
      throw new WebApplicationException(
          "Stock (" + stock + ") exceeds warehouse capacity (" + capacity + ").", 422);
    }
  }

  public void assertNewCapacityAccommodatesExistingStock(
      int newCapacity, int existingStock) {
    if (newCapacity < existingStock) {
      throw new WebApplicationException(
          "New warehouse capacity ("
              + newCapacity
              + ") cannot accommodate the existing stock ("
              + existingStock
              + ") of the warehouse being replaced.",
          422);
    }
  }

  public void assertStockMatchesExistingWarehouse(int newStock, int existingStock) {
    if (newStock != existingStock) {
      throw new WebApplicationException(
          "Stock of the new warehouse ("
              + newStock
              + ") must match the stock of the replaced warehouse ("
              + existingStock
              + ").",
          422);
    }
  }
}
