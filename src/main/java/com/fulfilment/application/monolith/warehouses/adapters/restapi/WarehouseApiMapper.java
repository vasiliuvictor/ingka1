package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.ZonedDateTime;

@ApplicationScoped
public class WarehouseApiMapper {

  public com.warehouse.api.beans.Warehouse toApi(Warehouse w) {
    com.warehouse.api.beans.Warehouse api = new com.warehouse.api.beans.Warehouse();
    api.setId(w.businessUnitCode);
    api.setLocation(w.location);
    api.setCapacity(w.capacity);
    api.setStock(w.stock);
    return api;
  }

  public Warehouse toDomain(com.warehouse.api.beans.Warehouse api) {
    Warehouse w = new Warehouse();
    w.businessUnitCode = api.getId();
    w.location = api.getLocation();
    w.capacity = api.getCapacity();
    w.stock = api.getStock();
    w.creationAt = ZonedDateTime.now();
    return w;
  }
}
