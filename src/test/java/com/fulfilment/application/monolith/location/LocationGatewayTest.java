package com.fulfilment.application.monolith.location;

import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

public class LocationGatewayTest {

  private final LocationGateway locationGateway = new LocationGateway();

  @Test
  public void testWhenResolveExistingLocationShouldReturn() {
    Location location = locationGateway.resolveByIdentifier("ZWOLLE-001");

    assertEquals("ZWOLLE-001", location.identification);
    assertEquals(1, location.maxNumberOfWarehouses);
    assertEquals(40, location.maxCapacity);
  }

  @Test
  public void testWhenResolveUnknownLocationShouldReturnNull() {
    Location location = locationGateway.resolveByIdentifier("UNKNOWN-999");

    assertNull(location);
  }

  @Test
  public void testResolveAllKnownLocations() {
    String[] knownIds = {
      "ZWOLLE-001", "ZWOLLE-002", "AMSTERDAM-001", "AMSTERDAM-002",
      "TILBURG-001", "HELMOND-001", "EINDHOVEN-001", "VETSBY-001"
    };
    for (String id : knownIds) {
      Location loc = locationGateway.resolveByIdentifier(id);
      assertEquals(id, loc.identification, "Expected to find location: " + id);
    }
  }
}
