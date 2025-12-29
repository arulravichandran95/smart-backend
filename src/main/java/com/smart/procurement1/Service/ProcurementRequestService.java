package com.smart.procurement1.Service;

import com.smart.procurement1.model.ProcurementRequest;
import com.smart.procurement1.repository.ProcurementRequestRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProcurementRequestService {

    private final ProcurementRequestRepository repository;

    // ✅ Constructor injection (BEST PRACTICE)
    public ProcurementRequestService(ProcurementRequestRepository repository) {
        this.repository = repository;
    }

    /* ================= SUBMIT REQUEST ================= */
    public ProcurementRequest submitRequest(
            ProcurementRequest request,
            Authentication authentication) {

        request.setVendorUsername(authentication.getName());

        // Auto approval logic
        if (request.getQuantity() >= 3 && request.getPrice() <= 30000) {
            request.setStatus("APPROVED");
        } else {
            request.setStatus("PENDING");
        }

        return repository.save(request);
    }

    /* ================= VENDOR REQUESTS ================= */
    public List<ProcurementRequest> getRequestsByVendor(String username) {
        return repository.findByVendorUsername(username);
    }

    /* ================= ADMIN: APPROVED ================= */
    public List<ProcurementRequest> getApprovedRequests() {
        return repository.findByStatus("APPROVED");
    }

    /* ================= ADMIN: PENDING ================= */
    public List<ProcurementRequest> getPendingRequests() {
        return repository.findByStatus("PENDING");
    }

    /* ================= UPDATE ================= */
    public ProcurementRequest updateRequest(
            Long id,
            ProcurementRequest updated,
            Authentication authentication) {

        ProcurementRequest existing = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (!existing.getVendorUsername().equals(authentication.getName())) {
            throw new RuntimeException("Unauthorized");
        }

        if (!existing.getStatus().equals("PENDING")) {
            throw new RuntimeException("Only pending requests can be edited");
        }

        existing.setProductName(updated.getProductName());
        existing.setCategory(updated.getCategory());
        existing.setQuantity(updated.getQuantity());
        existing.setPrice(updated.getPrice());

        return repository.save(existing);
    }

    /* ================= DELETE ================= */
    public void deleteRequest(Long id, Authentication authentication) {

        ProcurementRequest request = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (!request.getVendorUsername().equals(authentication.getName())) {
            throw new RuntimeException("Unauthorized");
        }

        if (!request.getStatus().equals("PENDING")) {
            throw new RuntimeException("Cannot delete approved request");
        }

        repository.delete(request);
    }
    /* ================= UPDATE STATUS WITH REASON ================= */
    public ProcurementRequest updateStatus(
            Long id,
            String status,
            String reason) {

        ProcurementRequest request = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        request.setStatus(status);

        if ("REJECTED".equals(status)) {
            request.setRejectionReason(reason);
        } else {
            request.setRejectionReason(null); // clear if approved again
        }

        return repository.save(request);
    }

}
