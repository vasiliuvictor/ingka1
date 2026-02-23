package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;
import java.time.ZoneId;

@ApplicationScoped
public class WarehouseMapper {

  public DbWarehouse toDbWarehouse(Warehouse warehouse) {
    DbWarehouse db = new DbWarehouse();
    db.businessUnitCode = warehouse.businessUnitCode;
    db.location = warehouse.location;
    db.capacity = warehouse.capacity;
    db.stock = warehouse.stock;
    db.createdAt =
        warehouse.creationAt != null ? warehouse.creationAt.toLocalDateTime() : LocalDateTime.now();
    db.archivedAt =
        warehouse.archivedAt != null ? warehouse.archivedAt.toLocalDateTime() : null;
    return db;
  }

  public Warehouse toDomain(DbWarehouse db) {
    Warehouse w = new Warehouse();
    w.businessUnitCode = db.businessUnitCode;
    w.location = db.location;
    w.capacity = db.capacity;
    w.stock = db.stock;
    w.creationAt =
        db.createdAt != null ? db.createdAt.atZone(ZoneId.systemDefault()) : null;
    w.archivedAt =
        db.archivedAt != null ? db.archivedAt.atZone(ZoneId.systemDefault()) : null;
    return w;
  }
}
