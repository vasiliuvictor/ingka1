package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.time.ZonedDateTime;
import java.util.List;

@ApplicationScoped
public class CreateWarehouseUseCase implements CreateWarehouseOperation {

  @Inject WarehouseStore warehouseStore;
  @Inject WarehouseValidationService validationService;

  @Override
  public void create(Warehouse warehouse) {
    validationService.assertBusinessUnitCodeIsUnique(warehouse.businessUnitCode);

    Location location = validationService.assertLocationExists(warehouse.location);

    List<Warehouse> activeAtLocation = warehouseStore.findActiveByLocation(warehouse.location);
    validationService.assertMaxWarehousesNotReached(location, activeAtLocation, null);

    validationService.assertCapacityWithinLocationLimit(
        location, activeAtLocation, warehouse.capacity, null);

    if (warehouse.stock != null && warehouse.capacity != null) {
      validationService.assertCapacityCanHandleStock(warehouse.capacity, warehouse.stock);
    }

    warehouse.creationAt = ZonedDateTime.now();
    warehouseStore.create(warehouse);
  }
}
