package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class WarehouseRepository implements WarehouseStore, PanacheRepository<DbWarehouse> {

  @Inject WarehouseMapper mapper;

  @Override
  public void create(Warehouse warehouse) {
    persist(mapper.toDbWarehouse(warehouse));
  }

  @Override
  public void update(Warehouse warehouse) {
    DbWarehouse db = find("businessUnitCode", warehouse.businessUnitCode).firstResult();
    if (db == null) {
      return;
    }
    db.location = warehouse.location;
    db.capacity = warehouse.capacity;
    db.stock = warehouse.stock;
    db.archivedAt =
        warehouse.archivedAt != null ? warehouse.archivedAt.toLocalDateTime() : null;
  }

  @Override
  public void remove(Warehouse warehouse) {
    DbWarehouse db = find("businessUnitCode", warehouse.businessUnitCode).firstResult();
    if (db != null) {
      delete(db);
    }
  }

  @Override
  public Warehouse findWarehouseById(Long id) {
    DbWarehouse db = findById(id);
    return db != null ? mapper.toDomain(db) : null;
  }

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    DbWarehouse db = find("businessUnitCode", buCode).firstResult();
    return db != null ? mapper.toDomain(db) : null;
  }

  @Override
  public List<Warehouse> findAllActive() {
    return find("archivedAt IS NULL").stream()
        .map(mapper::toDomain)
        .collect(Collectors.toList());
  }

  @Override
  public List<Warehouse> findActiveByLocation(String locationIdentifier) {
    return find("location = ?1 AND archivedAt IS NULL", locationIdentifier).stream()
        .map(mapper::toDomain)
        .collect(Collectors.toList());
  }
}
