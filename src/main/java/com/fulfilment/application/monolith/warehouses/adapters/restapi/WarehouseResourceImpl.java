package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.warehouse.api.WarehouseResource;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.WebApplicationException;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class WarehouseResourceImpl implements WarehouseResource {

  @Inject CreateWarehouseOperation createWarehouseOperation;
  @Inject ArchiveWarehouseOperation archiveWarehouseOperation;
  @Inject WarehouseStore warehouseStore;
  @Inject WarehouseApiMapper apiMapper;

  @Override
  public List<com.warehouse.api.beans.Warehouse> listAllWarehousesUnits() {
    return warehouseStore.findAllActive().stream()
        .map(apiMapper::toApi)
        .collect(Collectors.toList());
  }

  @Override
  @Transactional
  public com.warehouse.api.beans.Warehouse createANewWarehouseUnit(
      @NotNull com.warehouse.api.beans.Warehouse data) {
    Warehouse domain = apiMapper.toDomain(data);
    createWarehouseOperation.create(domain);
    return data;
  }

  @Override
  public com.warehouse.api.beans.Warehouse getAWarehouseUnitByID(String id) {
    Warehouse warehouse = resolveWarehouse(id);
    return apiMapper.toApi(warehouse);
  }

  @Override
  @Transactional
  public void archiveAWarehouseUnitByID(String id) {
    Warehouse warehouse = resolveWarehouse(id);
    archiveWarehouseOperation.archive(warehouse);
  }

  private Warehouse resolveWarehouse(String id) {
    Warehouse warehouse = resolveByNumericId(id);
    if (warehouse == null) {
      warehouse = warehouseStore.findByBusinessUnitCode(id);
    }
    if (warehouse == null) {
      throw new WebApplicationException("Warehouse not found: " + id, 404);
    }
    return warehouse;
  }

  private Warehouse resolveByNumericId(String id) {
    try {
      return warehouseStore.findWarehouseById(Long.parseLong(id));
    } catch (NumberFormatException e) {
      return null;
    }
  }
}
