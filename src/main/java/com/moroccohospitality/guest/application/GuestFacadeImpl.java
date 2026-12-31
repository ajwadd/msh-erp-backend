package com.moroccohospitality.guest.application;

import com.moroccohospitality.guest.api.GuestFacade;
import com.moroccohospitality.guest.infrastructure.persistence.GuestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class GuestFacadeImpl implements GuestFacade {

    private final GuestRepository guestRepository;

    public GuestFacadeImpl(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean guestExists(UUID guestId, UUID tenantId) {
        return guestRepository.findByIdAndTenantId(guestId, tenantId).isPresent();
    }
}
