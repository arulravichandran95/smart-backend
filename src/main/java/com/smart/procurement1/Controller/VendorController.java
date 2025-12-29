package com.smart.procurement1.Controller;

import com.smart.procurement1.Service.ProcurementRequestService;
import com.smart.procurement1.model.ProcurementRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendor")
@CrossOrigin(origins = "http://localhost:5173")
public class VendorController {

    @Autowired
    private ProcurementRequestService service;

    // ✅ SUBMIT REQUEST
    @PostMapping("/submit")
    public ProcurementRequest submitRequest(
            @RequestBody ProcurementRequest request,
            Authentication authentication) {

        return service.submitRequest(request, authentication);
    }

    // ✅ FETCH STATUS (PENDING / APPROVED / REJECTED)
    @GetMapping("/status")
    public List<ProcurementRequest> getStatus(Authentication authentication) {
        String vendorUsername = authentication.getName();
        return service.getRequestsByVendor(vendorUsername);
    }

    // ✅ FETCH HISTORY (same data, can be filtered later)
    @GetMapping("/history")
    public List<ProcurementRequest> getHistory(Authentication authentication) {
        String vendorUsername = authentication.getName();
        return service.getRequestsByVendor(vendorUsername);
    }
    @GetMapping("/my-requests")
    public List<ProcurementRequest> myRequests(Authentication auth) {
        return service.getRequestsByVendor(auth.getName());
    }

    @PutMapping("/update/{id}")
    public ProcurementRequest update(
            @PathVariable Long id,
            @RequestBody ProcurementRequest req,
            Authentication auth) {
        return service.updateRequest(id, req, auth);
    }

    @DeleteMapping("/delete/{id}")
    public void delete(
            @PathVariable Long id,
            Authentication auth) {
        service.deleteRequest(id, auth);
    }

}
