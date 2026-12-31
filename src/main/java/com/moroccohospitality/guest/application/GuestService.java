package com.moroccohospitality.guest.application;

import com.moroccohospitality.guest.infrastructure.persistence.GuestEntity;
import com.moroccohospitality.guest.infrastructure.persistence.GuestRepository;
import com.moroccohospitality.guest.presentation.dto.CreateGuestRequest;
import com.moroccohospitality.guest.presentation.dto.DuplicateCheckResponse;
import com.moroccohospitality.shared.error.BusinessException;
import com.moroccohospitality.shared.error.ResourceNotFoundException;
import com.moroccohospitality.shared.tenant.TenantContext;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class GuestService {

    private final GuestRepository guestRepository;

    public GuestService(GuestRepository guestRepository) {
        this.guestRepository = guestRepository;
    }

    @Transactional
    public GuestEntity createGuest(CreateGuestRequest request) {
        UUID tenantId = TenantContext.getRequiredTenantId();

        // Contrôle de détection précoce de doublons
        DuplicateCheckResponse dup = checkDuplicate(request.email(), request.phone(), request.passportOrCin());
        if (dup.hasDuplicate()) {
            throw new BusinessException("Doublon détecté : Un voyageur existe déjà avec " + dup.matchedBy() + " (" + dup.guestFullName() + ")");
        }

        GuestEntity guest = new GuestEntity(
                tenantId,
                request.firstName(),
                request.lastName(),
                request.email(),
                request.phone(),
                request.nationality() != null ? request.nationality() : "Moroccan",
                request.passportOrCin()
        );
        guest.setPreferences(request.preferences());
        if (request.marketingConsent() != null) {
            guest.setMarketingConsent(request.marketingConsent());
        }
        if (request.dataProcessingConsent() != null) {
            guest.setDataProcessingConsent(request.dataProcessingConsent());
        }
        return guestRepository.save(guest);
    }

    @Transactional(readOnly = true)
    public DuplicateCheckResponse checkDuplicate(String email, String phone, String passportOrCin) {
        UUID tenantId = TenantContext.getRequiredTenantId();

        if (email != null && !email.isBlank()) {
            Optional<GuestEntity> byEmail = guestRepository.findByEmailAndTenantId(email.trim().toLowerCase(), tenantId);
            if (byEmail.isPresent()) {
                GuestEntity g = byEmail.get();
                return new DuplicateCheckResponse(true, g.getId(), "Email: " + email, g.getFirstName() + " " + g.getLastName());
            }
        }

        if (phone != null && !phone.isBlank()) {
            Optional<GuestEntity> byPhone = guestRepository.findByPhoneAndTenantId(phone.trim(), tenantId);
            if (byPhone.isPresent()) {
                GuestEntity g = byPhone.get();
                return new DuplicateCheckResponse(true, g.getId(), "Téléphone: " + phone, g.getFirstName() + " " + g.getLastName());
            }
        }

        if (passportOrCin != null && !passportOrCin.isBlank()) {
            Optional<GuestEntity> byCin = guestRepository.findByPassportOrCinAndTenantId(passportOrCin.trim().toUpperCase(), tenantId);
            if (byCin.isPresent()) {
                GuestEntity g = byCin.get();
                return new DuplicateCheckResponse(true, g.getId(), "CIN / Passeport: " + passportOrCin, g.getFirstName() + " " + g.getLastName());
            }
        }

        return new DuplicateCheckResponse(false, null, null, null);
    }

    @Transactional(readOnly = true)
    public List<GuestEntity> getGuests() {
        UUID tenantId = TenantContext.getRequiredTenantId();
        return guestRepository.findByTenantId(tenantId);
    }

    @Transactional(readOnly = true)
    public List<GuestEntity> searchGuests(String query) {
        UUID tenantId = TenantContext.getRequiredTenantId();
        if (query == null || query.isBlank()) {
            return getGuests();
        }
        return guestRepository.searchGuests(tenantId, query.trim());
    }

    @Transactional(readOnly = true)
    public GuestEntity getGuest(UUID id) {
        UUID tenantId = TenantContext.getRequiredTenantId();
        return guestRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("Voyageur introuvable: " + id));
    }
}
