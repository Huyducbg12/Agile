package udpm.hn.banmaytinh.core.admin.inventory.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.banmaytinh.core.admin.inventory.model.request.AdInventoryHistoryRequest;
import udpm.hn.banmaytinh.core.admin.inventory.model.request.AdInventoryRequest;
import udpm.hn.banmaytinh.core.admin.inventory.model.request.AdInventoryTransactionRequest;
import udpm.hn.banmaytinh.core.admin.inventory.service.AdInventoryService;
import udpm.hn.banmaytinh.core.common.base.PageableObject;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.entity.LichSuTonKho;
import udpm.hn.banmaytinh.entity.SanPhamChiTiet;
import udpm.hn.banmaytinh.entity.TaiKhoan;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.infrastructure.constant.InventoryChangeType;
import udpm.hn.banmaytinh.infrastructure.security.AuthContextHolder;
import udpm.hn.banmaytinh.infrastructure.security.AuthUserPrincipal;
import udpm.hn.banmaytinh.repository.LichSuTonKhoRepository;
import udpm.hn.banmaytinh.repository.TaiKhoanRepository;
import udpm.hn.banmaytinh.utils.Helper;
import udpm.hn.banmaytinh.core.admin.inventory.repository.AdInventoryHistoryRepository;
import udpm.hn.banmaytinh.core.admin.inventory.repository.AdInventoryRepository;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdInventoryServiceImpl implements AdInventoryService {

    private final AdInventoryRepository inventoryRepository;
    private final AdInventoryHistoryRepository inventoryHistoryRepository;
    private final LichSuTonKhoRepository lichSuTonKhoRepository;
    private final TaiKhoanRepository taiKhoanRepository;

    @Override
    public ResponseObject<?> getInventoryPage(AdInventoryRequest request) {
        return new ResponseObject<>(
                PageableObject.of(inventoryRepository.getInventoryPage(
                        normalize(request.getKeyword()),
                        normalize(request.getProductId()),
                        request.getStatus(),
                        request.getLowStockOnly(),
                        request.getLowStockThreshold() == null || request.getLowStockThreshold() < 0 ? 5 : request.getLowStockThreshold(),
                        Helper.createPageable(request, "lastModifiedDate")
                )),
                HttpStatus.OK,
                "Lay danh sach ton kho thanh cong"
        );
    }

    @Override
    public ResponseObject<?> getInventoryHistoryPage(AdInventoryHistoryRequest request) {
        return new ResponseObject<>(
                PageableObject.of(inventoryHistoryRepository.getInventoryHistoryPage(
                        normalize(request.getProductDetailId()),
                        request.getChangeType(),
                        normalize(request.getReferenceCode()),
                        request.getFromDate(),
                        request.getToDate(),
                        Helper.createPageable(request, "thoiGianThucHien")
                )),
                HttpStatus.OK,
                "Lay lich su ton kho thanh cong"
        );
    }

    @Override
    @Transactional
    public ResponseObject<?> importStock(AdInventoryTransactionRequest request) {
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            return ResponseObject.errorForward("So luong nhap kho phai lon hon 0", HttpStatus.BAD_REQUEST);
        }
        return applyInventoryChange(request, InventoryChangeType.IMPORT, request.getQuantity());
    }

    @Override
    @Transactional
    public ResponseObject<?> exportStock(AdInventoryTransactionRequest request) {
        if (request.getQuantity() == null || request.getQuantity() <= 0) {
            return ResponseObject.errorForward("So luong xuat kho phai lon hon 0", HttpStatus.BAD_REQUEST);
        }
        return applyInventoryChange(request, InventoryChangeType.EXPORT, -request.getQuantity());
    }

    @Override
    @Transactional
    public ResponseObject<?> adjustStock(AdInventoryTransactionRequest request) {
        if (request.getQuantity() == null || request.getQuantity() == 0) {
            return ResponseObject.errorForward("So luong dieu chinh phai khac 0", HttpStatus.BAD_REQUEST);
        }
        return applyInventoryChange(request, InventoryChangeType.ADJUST, request.getQuantity());
    }

    private ResponseObject<?> applyInventoryChange(AdInventoryTransactionRequest request, InventoryChangeType changeType, int quantityDelta) {
        SanPhamChiTiet productDetail = inventoryRepository.findById(request.getProductDetailId()).orElse(null);
        if (productDetail == null) {
            return ResponseObject.errorForward("Khong tim thay san pham chi tiet", HttpStatus.NOT_FOUND);
        }

        int currentQuantity = productDetail.getSoLuong() == null ? 0 : productDetail.getSoLuong();
        if (request.getExpectedCurrentQuantity() != null && currentQuantity != request.getExpectedCurrentQuantity()) {
            return ResponseObject.errorForward("Ton kho da thay doi, vui long tai lai du lieu truoc khi thao tac", HttpStatus.CONFLICT);
        }

        int afterQuantity = currentQuantity + quantityDelta;
        if (afterQuantity < 0) {
            return ResponseObject.errorForward("Khong the xuat hoac dieu chinh ton kho am", HttpStatus.BAD_REQUEST);
        }

        productDetail.setSoLuong(afterQuantity);
        inventoryRepository.save(productDetail);

        LichSuTonKho lichSuTonKho = createInventoryHistory(productDetail, changeType, currentQuantity, quantityDelta, afterQuantity, request);
        lichSuTonKhoRepository.save(lichSuTonKho);

        Map<String, Object> response = new HashMap<>();
        response.put("productDetailId", productDetail.getId());
        response.put("productDetailCode", productDetail.getMa());
        response.put("beforeQuantity", currentQuantity);
        response.put("changeQuantity", quantityDelta);
        response.put("afterQuantity", afterQuantity);
        response.put("changeType", changeType);
        response.put("historyCode", lichSuTonKho.getMaLichSu());

        return ResponseObject.successForward(response, switch (changeType) {
            case IMPORT -> "Nhap kho thanh cong";
            case EXPORT -> "Xuat kho thanh cong";
            case ADJUST -> "Dieu chinh ton kho thanh cong";
        });
    }

    private LichSuTonKho createInventoryHistory(
            SanPhamChiTiet productDetail,
            InventoryChangeType changeType,
            int beforeQuantity,
            int quantityDelta,
            int afterQuantity,
            AdInventoryTransactionRequest request
    ) {
        AuthUserPrincipal principal = AuthContextHolder.getRequired();
        TaiKhoan taiKhoan = taiKhoanRepository.findById(principal.getAccountId()).orElse(null);

        LichSuTonKho lichSuTonKho = new LichSuTonKho();
        lichSuTonKho.setSanPhamChiTiet(productDetail);
        lichSuTonKho.setTaiKhoan(taiKhoan);
        lichSuTonKho.setMaLichSu(generateHistoryCode());
        lichSuTonKho.setLoaiBienDong(changeType);
        lichSuTonKho.setSoLuongTruoc(beforeQuantity);
        lichSuTonKho.setSoLuongThayDoi(quantityDelta);
        lichSuTonKho.setSoLuongSau(afterQuantity);
        lichSuTonKho.setLyDo(Helper.replaceManySpaceToOneSpace(request.getReason()));
        lichSuTonKho.setMaThamChieu(normalize(request.getReferenceCode()));
        lichSuTonKho.setGhiChu(normalize(request.getNote()));
        lichSuTonKho.setTenNguoiThucHien(principal.getDisplayName());
        lichSuTonKho.setThoiGianThucHien(LocalDateTime.now());
        lichSuTonKho.setStatus(EntityStatus.ACTIVE);
        return lichSuTonKho;
    }

    private String generateHistoryCode() {
        List<String> existingCodes = lichSuTonKhoRepository.findAll().stream()
                .map(LichSuTonKho::getMaLichSu)
                .toList();
        return Helper.generateSequentialCode(existingCodes, "LSK_", 4);
    }

    private String normalize(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }
}
