package udpm.hn.banmaytinh.core.admin.inventory.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import udpm.hn.banmaytinh.core.admin.inventory.model.request.AdInventoryHistoryRequest;
import udpm.hn.banmaytinh.core.admin.inventory.model.request.AdInventoryRequest;
import udpm.hn.banmaytinh.core.admin.inventory.model.request.AdInventoryTransactionRequest;
import udpm.hn.banmaytinh.core.admin.inventory.service.AdInventoryService;
import udpm.hn.banmaytinh.infrastructure.constant.MappingConstants;
import udpm.hn.banmaytinh.utils.Helper;

@RestController
@RequiredArgsConstructor
@RequestMapping(MappingConstants.API_ADMIN_PREFIX_INVENTORY)
public class AdInventoryController {

    private final AdInventoryService inventoryService;

    @GetMapping
    public ResponseEntity<?> getInventoryPage(@ModelAttribute AdInventoryRequest request) {
        return Helper.createResponseEntity(inventoryService.getInventoryPage(request));
    }

    @GetMapping("/history")
    public ResponseEntity<?> getInventoryHistoryPage(@ModelAttribute AdInventoryHistoryRequest request) {
        return Helper.createResponseEntity(inventoryService.getInventoryHistoryPage(request));
    }

    @PostMapping("/import")
    public ResponseEntity<?> importStock(@Valid @RequestBody AdInventoryTransactionRequest request) {
        return Helper.createResponseEntity(inventoryService.importStock(request));
    }

    @PostMapping("/export")
    public ResponseEntity<?> exportStock(@Valid @RequestBody AdInventoryTransactionRequest request) {
        return Helper.createResponseEntity(inventoryService.exportStock(request));
    }

    @PostMapping("/adjust")
    public ResponseEntity<?> adjustStock(@Valid @RequestBody AdInventoryTransactionRequest request) {
        return Helper.createResponseEntity(inventoryService.adjustStock(request));
    }
}
