package com.nexustel.identity.service;

import com.nexustel.common.ApiException;
import com.nexustel.common.JwtService;
import com.nexustel.common.client.CatalogClient;
import com.nexustel.common.client.CustomerClient;
import com.nexustel.common.dto.Address;
import com.nexustel.common.dto.CustomerView;
import com.nexustel.common.dto.ProvisionRequest;
import com.nexustel.common.dto.UserSummary;
import com.nexustel.identity.entity.UserAccount;
import com.nexustel.identity.repo.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;
    private final CustomerClient customerClient;
    private final CatalogClient catalogClient;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwtService,
                       CustomerClient customerClient, CatalogClient catalogClient) {
        this.users = users;
        this.encoder = encoder;
        this.jwtService = jwtService;
        this.customerClient = customerClient;
        this.catalogClient = catalogClient;
    }

    public Map<String, Object> register(Map<String, Object> body) {
        String name = text(body.get("name"));
        String email = text(body.get("email"));
        String password = text(body.get("password"));
        String role = text(body.get("role"));
        if (role == null || role.isBlank()) {
            role = "CUSTOMER";
        }
        List<String> errors = new ArrayList<>();
        if (name == null || name.trim().length() < 2) {
            errors.add("Name must be at least 2 characters.");
        }
        if (email == null || !email.trim().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            errors.add("A valid email address is required.");
        }
        if (password == null || password.length() < 6) {
            errors.add("Password must be at least 6 characters.");
        }
        if (!List.of("ADMIN", "CUSTOMER", "SUPPORT").contains(role)) {
            errors.add("Invalid role selected.");
        }
        if (!errors.isEmpty()) {
            throw new ApiException(400, String.join(" ", errors));
        }
        String normalized = email.toLowerCase(Locale.ROOT).trim();
        if (users.findByEmail(normalized).isPresent()) {
            throw new ApiException(409, "An account with this email already exists.");
        }
        UserAccount user = new UserAccount();
        user.setName(name.trim());
        user.setEmail(normalized);
        user.setPasswordHash(encoder.encode(password));
        user.setRole(role);
        user.setStatus("ACTIVE");
        users.save(user);

        CustomerView customer = null;
        if ("CUSTOMER".equals(role)) {
            customer = provision(user.getId(), text(body.get("phone")), addressOf(body.get("address")));
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "Registration successful");
        response.put("token", jwtService.issue(user.getId(), user.getRole()));
        response.put("user", userPayload(user, customer, false));
        return response;
    }

    public Map<String, Object> login(Map<String, Object> body) {
        String email = text(body.get("email"));
        String password = text(body.get("password"));
        String requiredRole = text(body.get("requiredRole"));
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            throw new ApiException(400, "Please provide both email and password.");
        }
        UserAccount user = users.findByEmail(email.toLowerCase(Locale.ROOT).trim())
                .orElseThrow(() -> new ApiException(401, "Invalid email or password credentials."));
        if (!encoder.matches(password, user.getPasswordHash())) {
            throw new ApiException(401, "Invalid email or password credentials.");
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new ApiException(403, "Your account is deactivated. Contact support.");
        }
        if (requiredRole != null && !requiredRole.isBlank() && !requiredRole.equals(user.getRole())) {
            throw new ApiException(403, "Access Denied: Your account '" + user.getEmail()
                    + "' is registered as '" + user.getRole()
                    + "'. You cannot log in through the '" + requiredRole
                    + "' portal. Please select the '" + user.getRole() + "' tab to log in.");
        }
        CustomerView customer = "CUSTOMER".equals(user.getRole()) ? ensureCustomer(user.getId()) : null;
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("success", true);
        response.put("message", "Login successful");
        response.put("token", jwtService.issue(user.getId(), user.getRole()));
        response.put("user", userPayload(user, customer, true));
        return response;
    }

    public Map<String, Object> me(String userId) {
        UserAccount user = requireActive(userId);
        CustomerView customer = "CUSTOMER".equals(user.getRole()) ? ensureCustomer(user.getId()) : null;
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", user.getId());
        payload.put("name", user.getName());
        payload.put("email", user.getEmail());
        payload.put("role", user.getRole());
        payload.put("status", user.getStatus());
        payload.put("customer", customer);
        return Map.of("success", true, "user", payload);
    }

    public Map<String, Object> reset(Map<String, Object> body) {
        String email = text(body.get("email"));
        String newPassword = text(body.get("newPassword"));
        if (newPassword == null || newPassword.isBlank()) {
            newPassword = "Password@123";
        }
        if (email == null || email.isBlank()) {
            throw new ApiException(400, "Please provide email address.");
        }
        if (newPassword.length() < 6) {
            throw new ApiException(400, "New password must be at least 6 characters.");
        }
        UserAccount user = users.findByEmail(email.toLowerCase(Locale.ROOT).trim())
                .orElseThrow(() -> new ApiException(404, "Account with email '" + email + "' was not found in the system."));
        user.setPasswordHash(encoder.encode(newPassword));
        users.save(user);
        return Map.of("success", true, "message",
                "Password for " + user.getEmail() + " successfully reset to '" + newPassword + "'!");
    }

    public UserSummary requireForToken(String id) {
        UserAccount user = users.findById(id)
                .orElseThrow(() -> new ApiException(401, "The user belonging to this token no longer exists."));
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new ApiException(403, "Your account is inactive. Please contact support.");
        }
        return summary(user);
    }

    public List<UserSummary> search(String q) {
        return users.findByNameContainingIgnoreCaseOrEmailContainingIgnoreCase(q, q).stream().map(this::summary).toList();
    }

    public List<UserSummary> batch(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return users.findByIdIn(ids).stream().map(this::summary).toList();
    }

    private UserAccount requireActive(String userId) {
        UserAccount user = users.findById(userId)
                .orElseThrow(() -> new ApiException(401, "The user belonging to this token no longer exists."));
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new ApiException(403, "Your account is inactive. Please contact support.");
        }
        return user;
    }

    private CustomerView ensureCustomer(String userId) {
        try {
            return customerClient.byUser(userId);
        } catch (ApiException ex) {
            if (ex.getStatus() == 404) {
                return provision(userId, null, null);
            }
            throw ex;
        }
    }

    private CustomerView provision(String userId, String phone, Address address) {
        CustomerView customer = customerClient.provision(new ProvisionRequest(userId, phone, address));
        catalogClient.ensureDefault(Map.of("customerId", customer.getId()));
        return customer;
    }

    private Map<String, Object> userPayload(UserAccount user, CustomerView customer, boolean includePhone) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", user.getId());
        payload.put("name", user.getName());
        payload.put("email", user.getEmail());
        payload.put("role", user.getRole());
        if (customer == null) {
            payload.put("customer", null);
        } else if (includePhone) {
            payload.put("customer", Map.of(
                    "id", customer.getId(),
                    "customerCode", customer.getCustomerCode(),
                    "phone", customer.getPhone() == null ? "" : customer.getPhone()));
        } else {
            payload.put("customer", Map.of(
                    "id", customer.getId(),
                    "customerCode", customer.getCustomerCode()));
        }
        return payload;
    }

    private UserSummary summary(UserAccount user) {
        return new UserSummary(user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getStatus());
    }

    private static String text(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    @SuppressWarnings("unchecked")
    private static Address addressOf(Object raw) {
        if (!(raw instanceof Map<?, ?> map)) {
            return null;
        }
        Address address = new Address();
        address.setStreet(text(map.get("street")));
        address.setCity(text(map.get("city")));
        address.setState(text(map.get("state")));
        address.setPincode(text(map.get("pincode")));
        return address;
    }
}
