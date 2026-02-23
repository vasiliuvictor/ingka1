package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.WebApplicationException;
import java.util.List;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  @Inject WarehouseStore warehouseStore;
  @Inject WarehouseValidationService validationService;

  @Override
  public void replace(Warehouse newWarehouse) {

    Warehouse existing =
        warehouseStore.findByBusinessUnitCode(newWarehouse.businessUnitCode);
    if (existing == null) {
      throw new WebApplicationException(
          "Warehouse '" + newWarehouse.businessUnitCode + "' not found.", 404);
    }

    Location location = validationService.assertLocationExists(newWarehouse.location);

    List<Warehouse> activeAtLocation = warehouseStore.findActiveByLocation(newWarehouse.location);

    validationService.assertMaxWarehousesNotReached(location, activeAtLocation, existing.businessUnitCode);

    validationService.assertCapacityWithinLocationLimit(location, activeAtLocation, newWarehouse.capacity, existing.businessUnitCode);

    if (newWarehouse.stock != null && newWarehouse.capacity != null) {
      validationService.assertCapacityCanHandleStock(newWarehouse.capacity, newWarehouse.stock);
    }

    validationService.assertNewCapacityAccommodatesExistingStock(
        newWarehouse.capacity, existing.stock);

    validationService.assertStockMatchesExistingWarehouse(newWarehouse.stock, existing.stock);

    warehouseStore.update(newWarehouse);
  }
}
