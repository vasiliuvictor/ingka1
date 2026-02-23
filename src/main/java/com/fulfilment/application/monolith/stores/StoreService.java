package com.fulfilment.application.monolith.stores;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.WebApplicationException;

/**
 * Using here Transactional to ensure that the legacy system sync is only triggered after the transaction is committed, and not before.
 */
@ApplicationScoped
public class StoreService {

  @Transactional
  public void create(Store store) {
    store.persist();
  }

  @Transactional
  public Store update(Long id, Store updatedStore) {
    Store entity = Store.findById(id);
    if (entity == null) {
      throw new WebApplicationException("Store with id of " + id + " does not exist.", 404);
    }
    entity.name = updatedStore.name;
    entity.quantityProductsInStock = updatedStore.quantityProductsInStock;
    return entity;
  }

  @Transactional
  public Store patch(Long id, Store updatedStore) {
    Store entity = Store.findById(id);
    if (entity == null) {
      throw new WebApplicationException("Store with id of " + id + " does not exist.", 404);
    }
    if (entity.name != null) {
      entity.name = updatedStore.name;
    }
    if (entity.quantityProductsInStock != 0) {
      entity.quantityProductsInStock = updatedStore.quantityProductsInStock;
    }
    return entity;
  }

  @Transactional
  public void delete(Long id) {
    Store entity = Store.findById(id);
    if (entity == null) {
      throw new WebApplicationException("Store with id of " + id + " does not exist.", 404);
    }
    entity.delete();
  }
}