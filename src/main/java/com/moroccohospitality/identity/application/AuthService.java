package com.moroccohospitality.identity.application;

import com.moroccohospitality.config.JwtTokenProvider;
import com.moroccohospitality.identity.domain.Role;
import com.moroccohospitality.identity.infrastructure.persistence.*;
import com.moroccohospitality.identity.presentation.dto.AuthResponse;
import com.moroccohospitality.identity.presentation.dto.LoginRequest;
import com.moroccohospitality.identity.presentation.dto.RegisterTenantRequest;
import com.moroccohospitality.shared.error.BusinessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuthService {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final MembershipRepository membershipRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(
            TenantRepository tenantRepository,
            UserRepository userRepository,
            MembershipRepository membershipRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider
    ) {
        this.tenantRepository = tenantRepository;
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public AuthResponse registerTenant(RegisterTenantRequest request) {
        if (tenantRepository.existsBySubdomain(request.subdomain())) {
            throw new BusinessException("Ce sous-domaine d'organisation existe déjà");
        }
        if (userRepository.existsByEmail(request.adminEmail())) {
            throw new BusinessException("Cette adresse email est déjà enregistrée");
        }

        TenantEntity tenant = new TenantEntity(request.organizationName(), request.subdomain().toLowerCase());
        tenant = tenantRepository.save(tenant);

        UserEntity user = new UserEntity(
                request.adminEmail(),
                passwordEncoder.encode(request.password()),
                request.firstName(),
                request.lastName(),
                request.phone()
        );
        user = userRepository.save(user);

        MembershipEntity membership = new MembershipEntity(tenant, user, Role.PROPERTY_ADMIN);
        membershipRepository.save(membership);

        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), tenant.getId(), Role.PROPERTY_ADMIN.name());

        return new AuthResponse(
                token,
                user.getId(),
                user.getEmail(),
                user.getFirstName() + " " + user.getLastName(),
                tenant.getId(),
                tenant.getName(),
                Role.PROPERTY_ADMIN.name()
        );
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        UserEntity user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BusinessException("Identifiants de connexion invalides"));

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException("Identifiants de connexion invalides");
        }

        List<MembershipEntity> memberships = membershipRepository.findByUserIdWithTenant(user.getId());
        if (memberships.isEmpty()) {
            throw new BusinessException("Aucune organisation associée à cet utilisateur");
        }

        MembershipEntity activeMembership = memberships.get(0);
        TenantEntity tenant = activeMembership.getTenant();
        String role = activeMembership.getRole().name();

        String token = jwtTokenProvider.generateToken(user.getId(), user.getEmail(), tenant.getId(), role);

        return new AuthResponse(
                token,
                user.getId(),
                user.getEmail(),
                user.getFirstName() + " " + user.getLastName(),
                tenant.getId(),
                tenant.getName(),
                role
        );
    }
}
