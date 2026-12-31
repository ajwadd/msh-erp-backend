package com.moroccohospitality.guest.api;

import java.util.UUID;

public interface GuestFacade {
    boolean guestExists(UUID guestId, UUID tenantId);
}
