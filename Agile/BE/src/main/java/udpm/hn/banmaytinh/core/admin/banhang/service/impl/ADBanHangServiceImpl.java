package udpm.hn.banmaytinh.core.admin.banhang.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangAddProductRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangApplyVoucherRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangAssignCustomerRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangCancelRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangCheckoutRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangCreateHoaDonRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangProductRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.request.ADBanHangUpdateProductRequest;
import udpm.hn.banmaytinh.core.admin.banhang.model.response.ADBanHangCartItemResponse;
import udpm.hn.banmaytinh.core.admin.banhang.model.response.ADBanHangInvoiceDetailResponse;
import udpm.hn.banmaytinh.core.admin.banhang.model.response.ADBanHangVoucherResponse;
import udpm.hn.banmaytinh.core.admin.banhang.repository.ADBanHangHoaDonChiTietRepository;
import udpm.hn.banmaytinh.core.admin.banhang.repository.ADBanHangProductRepository;
import udpm.hn.banmaytinh.core.admin.banhang.repository.ADBanHangRepository;
import udpm.hn.banmaytinh.core.admin.banhang.service.ADBanHangService;
import udpm.hn.banmaytinh.core.admin.voucher.voucher.repository.AdVoucherRepository;
import udpm.hn.banmaytinh.core.admin.voucher.voucherudetail.repository.AdVoucherDetailRepository;
import udpm.hn.banmaytinh.core.common.base.PageableObject;
import udpm.hn.banmaytinh.core.common.base.ResponseObject;
import udpm.hn.banmaytinh.entity.HinhThucVanChuyen;
import udpm.hn.banmaytinh.entity.HoaDon;
import udpm.hn.banmaytinh.entity.HoaDonChiTiet;
import udpm.hn.banmaytinh.entity.Imei;
import udpm.hn.banmaytinh.entity.ImeiDaBan;
import udpm.hn.banmaytinh.entity.KhachHang;
import udpm.hn.banmaytinh.entity.LichSuTonKho;
import udpm.hn.banmaytinh.entity.NhanVien;
import udpm.hn.banmaytinh.entity.PhieuGiamGia;
import udpm.hn.banmaytinh.entity.PhieuGiamGiaChiTiet;
import udpm.hn.banmaytinh.entity.SanPham;
import udpm.hn.banmaytinh.entity.SanPhamChiTiet;
import udpm.hn.banmaytinh.entity.TaiKhoan;
import udpm.hn.banmaytinh.infrastructure.constant.EntityStatus;
import udpm.hn.banmaytinh.infrastructure.constant.InventoryChangeType;
import udpm.hn.banmaytinh.infrastructure.security.AuthContextHolder;
import udpm.hn.banmaytinh.infrastructure.security.AuthUserPrincipal;
import udpm.hn.banmaytinh.repository.HinhThucVanChuyenRepository;
import udpm.hn.banmaytinh.repository.ImeiRepository;
import udpm.hn.banmaytinh.repository.ImeiDaBanRepository;
import udpm.hn.banmaytinh.repository.KhachHangRepository;
import udpm.hn.banmaytinh.repository.LichSuTonKhoRepository;
import udpm.hn.banmaytinh.repository.NhanVienRepository;
import udpm.hn.banmaytinh.repository.TaiKhoanRepository;
import udpm.hn.banmaytinh.utils.Helper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ADBanHangServiceImpl implements ADBanHangService {

    private static final String LOAI_DON_TAI_QUAY = "TAI_QUAY";
    private static final int MAX_DRAFT_INVOICES = 10;
    private static final String MAX_DRAFT_INVOICES_MESSAGE = "Chỉ được tạo tối đa 10 hóa đơn chờ";

    private final ADBanHangRepository banHangRepository;
    private final ADBanHangProductRepository productRepository;
    private final ADBanHangHoaDonChiTietRepository hoaDonChiTietRepository;
    private final NhanVienRepository nhanVienRepository;
    private final KhachHangRepository khachHangRepository;
    private final HinhThucVanChuyenRepository hinhThucVanChuyenRepository;
    private final AdVoucherRepository voucherRepository;
    private final AdVoucherDetailRepository voucherDetailRepository;
    private final ImeiRepository imeiRepository;
    private final ImeiDaBanRepository imeiDaBanRepository;
    private final LichSuTonKhoRepository lichSuTonKhoRepository;
    private final TaiKhoanRepository taiKhoanRepository;

    @Override
    public ResponseObject<?> getDraftInvoices() {
        return ResponseObject.successForward(banHangRepository.getDraftInvoices(), "Lay danh sach hoa don nhap thanh cong");
    }

    @Override
    public ResponseObject<?> getProducts(ADBanHangProductRequest request) {
        return new ResponseObject<>(
                PageableObject.of(productRepository.getProducts(
                        normalize(request.getKeyword()),
                        request.getOnlyAvailable(),
                        Helper.createPageableWithoutSort(request)
                )),
                HttpStatus.OK,
                "Lay danh sach san pham ban hang thanh cong"
        );
    }

    @Override
    @Transactional
    public ResponseObject<?> createHoaDon(ADBanHangCreateHoaDonRequest request) {
        if (banHangRepository.countByStatusAndNgayThanhToanIsNull(EntityStatus.ACTIVE) >= MAX_DRAFT_INVOICES) {
            return ResponseObject.errorForward(MAX_DRAFT_INVOICES_MESSAGE, HttpStatus.BAD_REQUEST);
        }

        NhanVien nhanVien = resolveNhanVien(request == null ? null : request.getNhanVienId());
        if (nhanVien == null) {
            return ResponseObject.errorForward("Khong tim thay nhan vien thao tac", HttpStatus.BAD_REQUEST);
        }

        AuthUserPrincipal principal = AuthContextHolder.getRequired();

        HoaDon hoaDon = new HoaDon();
        hoaDon.setNhanVien(nhanVien);
        hoaDon.setMaHoaDon(generateInvoiceCode());
        hoaDon.setLoaiDon(normalizeLoaiDon(request == null ? null : request.getLoaiDon()));
        hoaDon.setPhiVanChuyen(BigDecimal.ZERO);
        hoaDon.setTongTien(BigDecimal.ZERO);
        hoaDon.setTongTienSauGiam(BigDecimal.ZERO);
        hoaDon.setGhiChu(normalize(request == null ? null : request.getGhiChu()));
        hoaDon.setCreatedBy(principal.getUsername());
        hoaDon.setUpdatedBy(principal.getUsername());
        hoaDon.setStatus(EntityStatus.ACTIVE);
        banHangRepository.save(hoaDon);
        log.info("POS_CREATE_DRAFT invoiceId={} invoiceCode={} actor={}", hoaDon.getId(), hoaDon.getMaHoaDon(), principal.getUsername());

        return ResponseObject.successForward(buildInvoiceDetail(hoaDon), "Tao hoa don nhap thanh cong");
    }

    @Override
    public ResponseObject<?> getInvoiceDetail(String id) {
        HoaDon hoaDon = banHangRepository.findDetailById(id).orElse(null);
        if (hoaDon == null) {
            return ResponseObject.errorForward("Khong tim thay hoa don", HttpStatus.NOT_FOUND);
        }
        return ResponseObject.successForward(buildInvoiceDetail(hoaDon), "Lay chi tiet hoa don thanh cong");
    }

    @Override
    @Transactional
    public ResponseObject<?> addProduct(String hoaDonId, ADBanHangAddProductRequest request) {
        HoaDon hoaDon = getDraftHoaDonForUpdate(hoaDonId);
        if (hoaDon == null) {
            return ResponseObject.errorForward("Hoa don khong ton tai hoac da thanh toan", HttpStatus.BAD_REQUEST);
        }

        SanPhamChiTiet sanPhamChiTiet = productRepository.findByIdForUpdate(request.getSanPhamChiTietId()).orElse(null);
        if (!isValidProductForSale(sanPhamChiTiet)) {
            return ResponseObject.errorForward("San pham chi tiet khong san sang de ban", HttpStatus.BAD_REQUEST);
        }

        HoaDonChiTiet hoaDonChiTiet = hoaDonChiTietRepository
                .findByHoaDonAndSanPhamChiTietForUpdate(hoaDonId, sanPhamChiTiet.getId(), EntityStatus.ACTIVE)
                .orElse(null);

        AuthUserPrincipal principal = AuthContextHolder.getRequired();
        BigDecimal donGia = resolveCurrentPrice(sanPhamChiTiet);
        ResponseObject<?> reserveResult = reserveStock(
                sanPhamChiTiet,
                request.getSoLuong(),
                hoaDon,
                principal,
                "Giữ hàng cho hóa đơn chờ",
                "Thêm sản phẩm vào hóa đơn chờ"
        );
        if (!reserveResult.isSuccess()) {
            return reserveResult;
        }

        if (hoaDonChiTiet == null) {
            hoaDonChiTiet = new HoaDonChiTiet();
            hoaDonChiTiet.setHoaDon(hoaDon);
            hoaDonChiTiet.setSanPhamChiTiet(sanPhamChiTiet);
            hoaDonChiTiet.setMaHoaDonChiTiet(generateInvoiceDetailCode());
            hoaDonChiTiet.setCreatedBy(principal.getUsername());
            hoaDonChiTiet.setStatus(EntityStatus.ACTIVE);
        }

        hoaDonChiTiet.setSoLuong(defaultQuantity(hoaDonChiTiet.getSoLuong()) + request.getSoLuong());
        hoaDonChiTiet.setGia(donGia);
        hoaDonChiTiet.setTongTien(donGia.multiply(BigDecimal.valueOf(defaultQuantity(hoaDonChiTiet.getSoLuong()))));
        hoaDonChiTiet.setUpdatedBy(principal.getUsername());
        hoaDonChiTietRepository.save(hoaDonChiTiet);
        log.info(
                "POS_ADD_ITEM invoiceId={} itemId={} productDetailId={} quantity={} actor={}",
                hoaDon.getId(),
                hoaDonChiTiet.getId(),
                sanPhamChiTiet.getId(),
                hoaDonChiTiet.getSoLuong(),
                principal.getUsername()
        );

        recalculateInvoice(hoaDon);
        return ResponseObject.successForward(buildInvoiceDetail(hoaDon), "Them san pham vao hoa don thanh cong");
    }

    @Override
    @Transactional
    public ResponseObject<?> updateProductQuantity(String hoaDonChiTietId, ADBanHangUpdateProductRequest request) {
        HoaDonChiTiet hoaDonChiTiet = hoaDonChiTietRepository.findByIdForUpdate(hoaDonChiTietId).orElse(null);
        if (hoaDonChiTiet == null || hoaDonChiTiet.getStatus() != EntityStatus.ACTIVE) {
            return ResponseObject.errorForward("Khong tim thay chi tiet hoa don", HttpStatus.NOT_FOUND);
        }

        HoaDon hoaDon = getDraftHoaDonForUpdate(hoaDonChiTiet.getHoaDon().getId());
        if (hoaDon == null) {
            return ResponseObject.errorForward("Hoa don khong con o trang thai nhap", HttpStatus.BAD_REQUEST);
        }

        SanPhamChiTiet sanPhamChiTiet = productRepository.findByIdForUpdate(hoaDonChiTiet.getSanPhamChiTiet().getId()).orElse(null);
        if (!isValidProductForSale(sanPhamChiTiet)) {
            return ResponseObject.errorForward("San pham chi tiet khong san sang de ban", HttpStatus.BAD_REQUEST);
        }

        AuthUserPrincipal principal = AuthContextHolder.getRequired();
        int currentQuantity = defaultQuantity(hoaDonChiTiet.getSoLuong());
        int nextQuantity = request.getSoLuong();
        int delta = nextQuantity - currentQuantity;

        if (delta > 0) {
            ResponseObject<?> reserveResult = reserveStock(
                    sanPhamChiTiet,
                    delta,
                    hoaDon,
                    principal,
                    "Tăng số lượng hóa đơn chờ",
                    "Tăng số lượng sản phẩm trên hóa đơn chờ"
            );
            if (!reserveResult.isSuccess()) {
                return reserveResult;
            }
        } else if (delta < 0) {
            releaseStock(
                    sanPhamChiTiet,
                    Math.abs(delta),
                    hoaDon,
                    principal,
                    "Giảm số lượng hóa đơn chờ",
                    "Hoàn lại tồn kho khi giảm số lượng sản phẩm"
            );
        }

        BigDecimal donGia = resolveCurrentPrice(sanPhamChiTiet);
        hoaDonChiTiet.setSoLuong(request.getSoLuong());
        hoaDonChiTiet.setGia(donGia);
        hoaDonChiTiet.setTongTien(donGia.multiply(BigDecimal.valueOf(request.getSoLuong())));
        hoaDonChiTiet.setUpdatedBy(principal.getUsername());
        hoaDonChiTietRepository.save(hoaDonChiTiet);
        log.info(
                "POS_UPDATE_ITEM invoiceId={} itemId={} productDetailId={} fromQuantity={} toQuantity={} actor={}",
                hoaDon.getId(),
                hoaDonChiTiet.getId(),
                sanPhamChiTiet.getId(),
                currentQuantity,
                nextQuantity,
                principal.getUsername()
        );

        recalculateInvoice(hoaDon);
        return ResponseObject.successForward(buildInvoiceDetail(hoaDon), "Cap nhat so luong san pham thanh cong");
    }

    @Override
    @Transactional
    public ResponseObject<?> removeProduct(String hoaDonChiTietId) {
        HoaDonChiTiet hoaDonChiTiet = hoaDonChiTietRepository.findByIdForUpdate(hoaDonChiTietId).orElse(null);
        if (hoaDonChiTiet == null || hoaDonChiTiet.getStatus() != EntityStatus.ACTIVE) {
            return ResponseObject.errorForward("Khong tim thay chi tiet hoa don", HttpStatus.NOT_FOUND);
        }

        HoaDon hoaDon = getDraftHoaDonForUpdate(hoaDonChiTiet.getHoaDon().getId());
        if (hoaDon == null) {
            return ResponseObject.errorForward("Hoa don khong con o trang thai nhap", HttpStatus.BAD_REQUEST);
        }

        AuthUserPrincipal principal = AuthContextHolder.getRequired();
        SanPhamChiTiet sanPhamChiTiet = productRepository.findByIdForUpdate(hoaDonChiTiet.getSanPhamChiTiet().getId()).orElse(null);
        if (sanPhamChiTiet != null) {
            releaseStock(
                    sanPhamChiTiet,
                    defaultQuantity(hoaDonChiTiet.getSoLuong()),
                    hoaDon,
                    principal,
                    "Xóa sản phẩm khỏi hóa đơn chờ",
                    "Hoàn lại tồn kho khi xóa sản phẩm khỏi hóa đơn chờ"
            );
        }

        hoaDonChiTiet.setStatus(EntityStatus.INACTIVE);
        hoaDonChiTiet.setSoLuong(0);
        hoaDonChiTiet.setTongTien(BigDecimal.ZERO);
        hoaDonChiTiet.setUpdatedBy(principal.getUsername());
        hoaDonChiTietRepository.save(hoaDonChiTiet);
        log.info(
                "POS_REMOVE_ITEM invoiceId={} itemId={} productDetailId={} actor={}",
                hoaDon.getId(),
                hoaDonChiTiet.getId(),
                hoaDonChiTiet.getSanPhamChiTiet() == null ? null : hoaDonChiTiet.getSanPhamChiTiet().getId(),
                principal.getUsername()
        );

        recalculateInvoice(hoaDon);
        return ResponseObject.successForward(buildInvoiceDetail(hoaDon), "Xoa san pham khoi hoa don thanh cong");
    }

    @Override
    @Transactional
    public ResponseObject<?> assignCustomer(String hoaDonId, ADBanHangAssignCustomerRequest request) {
        HoaDon hoaDon = getDraftHoaDon(hoaDonId);
        if (hoaDon == null) {
            return ResponseObject.errorForward("Hoa don khong ton tai hoac da thanh toan", HttpStatus.BAD_REQUEST);
        }

        KhachHang khachHang = khachHangRepository.findById(request.getKhachHangId()).orElse(null);
        if (khachHang == null || khachHang.getStatus() != EntityStatus.ACTIVE) {
            return ResponseObject.errorForward("Khach hang khong ton tai hoac da bi khoa", HttpStatus.BAD_REQUEST);
        }

        AuthUserPrincipal principal = AuthContextHolder.getRequired();
        hoaDon.setKhachHang(khachHang);
        if (isBlank(hoaDon.getTenNguoiNhan())) {
            hoaDon.setTenNguoiNhan(khachHang.getTenKhachHang());
        }
        if (isBlank(hoaDon.getSoDienThoaiNguoiNhan())) {
            hoaDon.setSoDienThoaiNguoiNhan(khachHang.getSdt());
        }
        hoaDon.setUpdatedBy(principal.getUsername());
        recalculateInvoice(hoaDon);

        return ResponseObject.successForward(buildInvoiceDetail(hoaDon), "Gan khach hang cho hoa don thanh cong");
    }

    @Override
    @Transactional
    public ResponseObject<?> clearCustomer(String hoaDonId) {
        HoaDon hoaDon = getDraftHoaDon(hoaDonId);
        if (hoaDon == null) {
            return ResponseObject.errorForward("Hoa don khong ton tai hoac da thanh toan", HttpStatus.BAD_REQUEST);
        }

        AuthUserPrincipal principal = AuthContextHolder.getRequired();
        hoaDon.setKhachHang(null);
        hoaDon.setUpdatedBy(principal.getUsername());
        recalculateInvoice(hoaDon);

        return ResponseObject.successForward(buildInvoiceDetail(hoaDon), "Bo chon khach hang thanh cong");
    }

    @Override
    @Transactional
    public ResponseObject<?> getApplicableVouchers(String hoaDonId) {
        HoaDon hoaDon = getDraftHoaDon(hoaDonId);
        if (hoaDon == null) {
            return ResponseObject.errorForward("Hoa don khong ton tai hoac da thanh toan", HttpStatus.BAD_REQUEST);
        }

        recalculateInvoice(hoaDon);
        BigDecimal tongTienHang = calculateSubtotal(hoaDon);
        return ResponseObject.successForward(buildApplicableVouchers(hoaDon, tongTienHang), "Lay danh sach voucher ap dung thanh cong");
    }

    @Override
    @Transactional
    public ResponseObject<?> applyVoucher(String hoaDonId, ADBanHangApplyVoucherRequest request) {
        HoaDon hoaDon = getDraftHoaDon(hoaDonId);
        if (hoaDon == null) {
            return ResponseObject.errorForward("Hoa don khong ton tai hoac da thanh toan", HttpStatus.BAD_REQUEST);
        }

        PhieuGiamGia voucher = voucherRepository.findById(request.getPhieuGiamGiaId()).orElse(null);
        if (voucher == null || voucher.getStatus() != EntityStatus.ACTIVE) {
            return ResponseObject.errorForward("Voucher khong ton tai hoac da ngung hoat dong", HttpStatus.BAD_REQUEST);
        }

        BigDecimal tongTienHang = calculateSubtotal(hoaDon);
        ResponseObject<?> validation = validateVoucherForInvoice(hoaDon, voucher, tongTienHang);
        if (!validation.isSuccess()) {
            return validation;
        }

        AuthUserPrincipal principal = AuthContextHolder.getRequired();
        hoaDon.setPhieuGiamGia(voucher);
        hoaDon.setUpdatedBy(principal.getUsername());
        recalculateInvoice(hoaDon);

        return ResponseObject.successForward(buildInvoiceDetail(hoaDon), "Ap voucher cho hoa don thanh cong");
    }

    @Override
    @Transactional
    public ResponseObject<?> clearVoucher(String hoaDonId) {
        HoaDon hoaDon = getDraftHoaDon(hoaDonId);
        if (hoaDon == null) {
            return ResponseObject.errorForward("Hoa don khong ton tai hoac da thanh toan", HttpStatus.BAD_REQUEST);
        }

        AuthUserPrincipal principal = AuthContextHolder.getRequired();
        hoaDon.setPhieuGiamGia(null);
        hoaDon.setUpdatedBy(principal.getUsername());
        recalculateInvoice(hoaDon);

        return ResponseObject.successForward(buildInvoiceDetail(hoaDon), "Bo ap dung voucher thanh cong");
    }

    @Override
    @Transactional
    public ResponseObject<?> checkout(String hoaDonId, ADBanHangCheckoutRequest request) {
        HoaDon hoaDon = getDraftHoaDonForUpdate(hoaDonId);
        if (hoaDon == null) {
            return ResponseObject.errorForward("Hoa don khong ton tai hoac da thanh toan", HttpStatus.BAD_REQUEST);
        }

        if (!isBlank(request.getKhachHangId())) {
            KhachHang khachHang = khachHangRepository.findById(request.getKhachHangId()).orElse(null);
            if (khachHang == null || khachHang.getStatus() != EntityStatus.ACTIVE) {
                return ResponseObject.errorForward("Khach hang khong ton tai hoac da bi khoa", HttpStatus.BAD_REQUEST);
            }
            hoaDon.setKhachHang(khachHang);
        }

        if (!isBlank(request.getHinhThucVanChuyenId())) {
            HinhThucVanChuyen hinhThucVanChuyen = hinhThucVanChuyenRepository.findById(request.getHinhThucVanChuyenId()).orElse(null);
            if (hinhThucVanChuyen == null || hinhThucVanChuyen.getStatus() != EntityStatus.ACTIVE) {
                return ResponseObject.errorForward("Hinh thuc van chuyen khong ton tai", HttpStatus.BAD_REQUEST);
            }
            hoaDon.setHinhThucVanChuyen(hinhThucVanChuyen);
        }

        if (!isBlank(request.getPhieuGiamGiaId())) {
            PhieuGiamGia voucher = voucherRepository.findById(request.getPhieuGiamGiaId()).orElse(null);
            if (voucher == null || voucher.getStatus() != EntityStatus.ACTIVE) {
                return ResponseObject.errorForward("Voucher khong ton tai hoac da ngung hoat dong", HttpStatus.BAD_REQUEST);
            }
            hoaDon.setPhieuGiamGia(voucher);
        }

        AuthUserPrincipal principal = AuthContextHolder.getRequired();
        hoaDon.setLoaiDon(normalizeLoaiDon(request.getLoaiDon() == null ? hoaDon.getLoaiDon() : request.getLoaiDon()));
        hoaDon.setPhiVanChuyen(defaultZero(request.getPhiVanChuyen() == null ? hoaDon.getPhiVanChuyen() : request.getPhiVanChuyen()));
        hoaDon.setTenNguoiNhan(resolveReceiverName(hoaDon, request));
        hoaDon.setDiaChiNguoiNhan(resolveReceiverAddress(hoaDon, request));
        hoaDon.setSoDienThoaiNguoiNhan(resolveReceiverPhone(hoaDon, request));
        hoaDon.setGhiChu(mergeNote(hoaDon.getGhiChu(), request.getGhiChu()));
        hoaDon.setUpdatedBy(principal.getUsername());

        if (!LOAI_DON_TAI_QUAY.equals(hoaDon.getLoaiDon())
                && (isBlank(hoaDon.getTenNguoiNhan()) || isBlank(hoaDon.getDiaChiNguoiNhan()) || isBlank(hoaDon.getSoDienThoaiNguoiNhan()))) {
            return ResponseObject.errorForward("Don giao hang bat buoc co thong tin nguoi nhan day du", HttpStatus.BAD_REQUEST);
        }

        PricingSummary pricingSummary = recalculateInvoice(hoaDon);
        List<HoaDonChiTiet> items = hoaDonChiTietRepository.findAllByHoaDonIdAndStatusForUpdate(hoaDon.getId(), EntityStatus.ACTIVE);
        if (items.isEmpty()) {
            return ResponseObject.errorForward("Hoa don chua co san pham", HttpStatus.BAD_REQUEST);
        }

        for (HoaDonChiTiet item : items) {
            if (!isValidProductForSale(item.getSanPhamChiTiet())) {
                return ResponseObject.errorForward("Co san pham khong con san sang de ban", HttpStatus.BAD_REQUEST);
            }
            if (item.getSoLuong() == null || item.getSoLuong() <= 0) {
                return ResponseObject.errorForward("Hoa don co san pham khong hop le", HttpStatus.BAD_REQUEST);
            }
        }

        for (HoaDonChiTiet item : items) {
            createImeiDaBanIfPossible(item, principal);
        }

        updateVoucherUsage(hoaDon);
        hoaDon.setTongTien(pricingSummary.getTongTien());
        hoaDon.setTongTienSauGiam(pricingSummary.getTongTienSauGiam());
        hoaDon.setNgayThanhToan(LocalDateTime.now());
        hoaDon.setUpdatedBy(principal.getUsername());
        banHangRepository.save(hoaDon);
        log.info("POS_CHECKOUT invoiceId={} invoiceCode={} actor={} total={}", hoaDon.getId(), hoaDon.getMaHoaDon(), principal.getUsername(), hoaDon.getTongTienSauGiam());

        return ResponseObject.successForward(buildInvoiceDetail(hoaDon), "Thanh toan hoa don thanh cong");
    }

    @Override
    @Transactional
    public ResponseObject<?> cancel(String hoaDonId, ADBanHangCancelRequest request) {
        HoaDon hoaDon = getDraftHoaDonForUpdate(hoaDonId);
        if (hoaDon == null) {
            return ResponseObject.errorForward("Hoa don khong ton tai hoac da thanh toan", HttpStatus.BAD_REQUEST);
        }

        AuthUserPrincipal principal = AuthContextHolder.getRequired();
        List<HoaDonChiTiet> items = hoaDonChiTietRepository.findAllByHoaDonIdAndStatusForUpdate(hoaDon.getId(), EntityStatus.ACTIVE);
        for (HoaDonChiTiet item : items) {
            SanPhamChiTiet sanPhamChiTiet = productRepository.findByIdForUpdate(item.getSanPhamChiTiet().getId()).orElse(null);
            if (sanPhamChiTiet != null) {
                releaseStock(
                        sanPhamChiTiet,
                        defaultQuantity(item.getSoLuong()),
                        hoaDon,
                        principal,
                        "Hủy hóa đơn chờ",
                        "Hoàn lại tồn kho khi hủy hóa đơn chờ"
                );
            }
            item.setStatus(EntityStatus.INACTIVE);
            item.setSoLuong(0);
            item.setTongTien(BigDecimal.ZERO);
            item.setUpdatedBy(principal.getUsername());
            hoaDonChiTietRepository.save(item);
        }

        hoaDon.setStatus(EntityStatus.INACTIVE);
        hoaDon.setGhiChu(mergeNote(hoaDon.getGhiChu(), request == null ? null : request.getLyDo()));
        hoaDon.setUpdatedBy(principal.getUsername());
        banHangRepository.save(hoaDon);
        log.info("POS_CANCEL_DRAFT invoiceId={} invoiceCode={} actor={}", hoaDon.getId(), hoaDon.getMaHoaDon(), principal.getUsername());

        return ResponseObject.successForward(buildInvoiceDetail(hoaDon), "Huy hoa don thanh cong");
    }

    private HoaDon getDraftHoaDon(String hoaDonId) {
        HoaDon hoaDon = banHangRepository.findDetailById(hoaDonId).orElse(null);
        if (hoaDon == null) {
            return null;
        }
        if (hoaDon.getStatus() != EntityStatus.ACTIVE || hoaDon.getNgayThanhToan() != null) {
            return null;
        }
        return hoaDon;
    }

    private HoaDon getDraftHoaDonForUpdate(String hoaDonId) {
        HoaDon hoaDon = banHangRepository.findDetailByIdForUpdate(hoaDonId).orElse(null);
        if (hoaDon == null) {
            return null;
        }
        if (hoaDon.getStatus() != EntityStatus.ACTIVE || hoaDon.getNgayThanhToan() != null) {
            return null;
        }
        return hoaDon;
    }

    private boolean isValidProductForSale(SanPhamChiTiet sanPhamChiTiet) {
        if (sanPhamChiTiet == null || sanPhamChiTiet.getStatus() != EntityStatus.ACTIVE) {
            return false;
        }
        SanPham sanPham = sanPhamChiTiet.getSanPham();
        return sanPham != null && sanPham.getStatus() == EntityStatus.ACTIVE;
    }

    private ADBanHangInvoiceDetailResponse buildInvoiceDetail(HoaDon hoaDon) {
        HoaDon invoice = banHangRepository.findDetailById(hoaDon.getId()).orElse(hoaDon);
        List<ADBanHangCartItemResponse> items = hoaDonChiTietRepository.getCartItems(invoice.getId());

        BigDecimal tongTienHang = items.stream()
                .map(item -> defaultZero(item.getTongTien()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tongTien = defaultZero(invoice.getTongTien());
        BigDecimal tongTienSauGiam = defaultZero(invoice.getTongTienSauGiam());
        BigDecimal giaTriGiam = tongTien.subtract(tongTienSauGiam);
        if (giaTriGiam.compareTo(BigDecimal.ZERO) < 0) {
            giaTriGiam = BigDecimal.ZERO;
        }

        int soLuongSanPham = items.stream()
                .map(ADBanHangCartItemResponse::getSoLuong)
                .filter(quantity -> quantity != null && quantity > 0)
                .mapToInt(Integer::intValue)
                .sum();

        return ADBanHangInvoiceDetailResponse.builder()
                .id(invoice.getId())
                .maHoaDon(invoice.getMaHoaDon())
                .loaiDon(invoice.getLoaiDon())
                .orderStatus(resolveOrderStatus(invoice))
                .nhanVienId(invoice.getNhanVien() == null ? null : invoice.getNhanVien().getId())
                .maNhanVien(invoice.getNhanVien() == null ? null : invoice.getNhanVien().getMaNhanVien())
                .tenNhanVien(invoice.getNhanVien() == null ? null : invoice.getNhanVien().getTenNhanVien())
                .khachHangId(invoice.getKhachHang() == null ? null : invoice.getKhachHang().getId())
                .maKhachHang(invoice.getKhachHang() == null ? null : invoice.getKhachHang().getMaKhachHang())
                .tenKhachHang(invoice.getKhachHang() == null ? null : invoice.getKhachHang().getTenKhachHang())
                .phieuGiamGiaId(invoice.getPhieuGiamGia() == null ? null : invoice.getPhieuGiamGia().getId())
                .maPhieuGiamGia(invoice.getPhieuGiamGia() == null ? null : invoice.getPhieuGiamGia().getMaPhieuGiamGia())
                .tenPhieuGiamGia(invoice.getPhieuGiamGia() == null ? null : invoice.getPhieuGiamGia().getTenPhieu())
                .hinhThucVanChuyenId(invoice.getHinhThucVanChuyen() == null ? null : invoice.getHinhThucVanChuyen().getId())
                .tenHinhThucVanChuyen(invoice.getHinhThucVanChuyen() == null ? null : invoice.getHinhThucVanChuyen().getTenHinhThuc())
                .tongTienHang(tongTienHang)
                .phiVanChuyen(defaultZero(invoice.getPhiVanChuyen()))
                .giaTriGiamVoucher(giaTriGiam)
                .tongTienThanhToan(tongTienSauGiam)
                .tenNguoiNhan(invoice.getTenNguoiNhan())
                .diaChiNguoiNhan(invoice.getDiaChiNguoiNhan())
                .soDienThoaiNguoiNhan(invoice.getSoDienThoaiNguoiNhan())
                .ghiChu(invoice.getGhiChu())
                .createdDate(invoice.getCreatedDate())
                .ngayThanhToan(invoice.getNgayThanhToan())
                .soLuongSanPham(soLuongSanPham)
                .items(items)
                .build();
    }

    private PricingSummary recalculateInvoice(HoaDon hoaDon) {
        List<HoaDonChiTiet> items = hoaDonChiTietRepository.findAllByHoaDon_IdAndStatus(hoaDon.getId(), EntityStatus.ACTIVE);
        AuthUserPrincipal principal = AuthContextHolder.getRequired();
        BigDecimal tongTienHang = BigDecimal.ZERO;

        for (HoaDonChiTiet item : items) {
            BigDecimal donGia = resolveCurrentPrice(item.getSanPhamChiTiet());
            item.setGia(donGia);
            item.setTongTien(donGia.multiply(BigDecimal.valueOf(defaultQuantity(item.getSoLuong()))));
            item.setUpdatedBy(principal.getUsername());
            hoaDonChiTietRepository.save(item);
            tongTienHang = tongTienHang.add(defaultZero(item.getTongTien()));
        }

        BigDecimal phiVanChuyen = defaultZero(hoaDon.getPhiVanChuyen());
        BigDecimal tongTien = tongTienHang.add(phiVanChuyen);
        BigDecimal giaTriGiam = calculateVoucherDiscount(hoaDon, tongTienHang, true);
        BigDecimal tongTienSauGiam = tongTien.subtract(giaTriGiam);
        if (tongTienSauGiam.compareTo(BigDecimal.ZERO) < 0) {
            tongTienSauGiam = BigDecimal.ZERO;
        }

        hoaDon.setTongTien(tongTien);
        hoaDon.setTongTienSauGiam(tongTienSauGiam);
        hoaDon.setUpdatedBy(principal.getUsername());
        banHangRepository.save(hoaDon);
        return new PricingSummary(tongTien, tongTienSauGiam);
    }

    private BigDecimal calculateSubtotal(HoaDon hoaDon) {
        return hoaDonChiTietRepository.findAllByHoaDon_IdAndStatus(hoaDon.getId(), EntityStatus.ACTIVE).stream()
                .map(item -> resolveCurrentPrice(item.getSanPhamChiTiet()).multiply(BigDecimal.valueOf(defaultQuantity(item.getSoLuong()))))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<ADBanHangVoucherResponse> buildApplicableVouchers(HoaDon hoaDon, BigDecimal tongTienHang) {
        LocalDateTime now = LocalDateTime.now();
        List<ADBanHangVoucherResponse> responses = new ArrayList<>();

        for (PhieuGiamGia voucher : voucherRepository.findAll()) {
            if (voucher.getStatus() != EntityStatus.ACTIVE || voucher.getNgayBatDau() == null || voucher.getNgayKetThuc() == null) {
                continue;
            }
            if (voucher.getNgayBatDau().isAfter(now) || voucher.getNgayKetThuc().isBefore(now)) {
                continue;
            }

            ResponseObject<?> validation = validateVoucherForInvoice(hoaDon, voucher, tongTienHang);
            if (!validation.isSuccess()) {
                continue;
            }

            responses.add(ADBanHangVoucherResponse.builder()
                    .id(voucher.getId())
                    .maPhieuGiamGia(voucher.getMaPhieuGiamGia())
                    .tenPhieu(voucher.getTenPhieu())
                    .loaiPhieu(voucher.getLoaiPhieu())
                    .giaTriGiam(resolveVoucherValue(voucher))
                    .giamToiDa(voucher.getGiamToiDa())
                    .giaTriDuKienGiam(calculateDiscountValue(voucher, tongTienHang))
                    .ngayBatDau(voucher.getNgayBatDau())
                    .ngayKetThuc(voucher.getNgayKetThuc())
                    .caNhan(voucherDetailRepository.countByPhieuGiamGia_Id(voucher.getId()) > 0)
                    .build());
        }

        responses.sort(Comparator.comparing(ADBanHangVoucherResponse::getGiaTriDuKienGiam, Comparator.nullsLast(BigDecimal::compareTo)).reversed());
        return responses;
    }

    private ResponseObject<?> validateVoucherForInvoice(HoaDon hoaDon, PhieuGiamGia voucher, BigDecimal tongTienHang) {
        LocalDateTime now = LocalDateTime.now();
        if (voucher.getStatus() != EntityStatus.ACTIVE) {
            return ResponseObject.errorForward("Voucher da ngung hoat dong", HttpStatus.BAD_REQUEST);
        }
        if (voucher.getNgayBatDau() == null || voucher.getNgayKetThuc() == null
                || voucher.getNgayBatDau().isAfter(now) || voucher.getNgayKetThuc().isBefore(now)) {
            return ResponseObject.errorForward("Voucher khong nam trong thoi gian ap dung", HttpStatus.BAD_REQUEST);
        }
        if (tongTienHang.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseObject.errorForward("Hoa don chua co gia tri de ap voucher", HttpStatus.BAD_REQUEST);
        }

        long assignedCustomerCount = voucherDetailRepository.countByPhieuGiamGia_Id(voucher.getId());
        if (assignedCustomerCount > 0) {
            if (hoaDon.getKhachHang() == null) {
                return ResponseObject.errorForward("Voucher nay chi ap dung cho khach hang duoc chi dinh", HttpStatus.BAD_REQUEST);
            }

            PhieuGiamGiaChiTiet detail = voucherDetailRepository
                    .findByPhieuGiamGia_IdAndKhachHang_Id(voucher.getId(), hoaDon.getKhachHang().getId())
                    .orElse(null);
            if (detail == null || detail.getStatus() != EntityStatus.ACTIVE) {
                return ResponseObject.errorForward("Khach hang hien tai khong duoc ap dung voucher nay", HttpStatus.BAD_REQUEST);
            }
        }

        return ResponseObject.successForward(Boolean.TRUE, "VALID");
    }

    private BigDecimal calculateVoucherDiscount(HoaDon hoaDon, BigDecimal tongTienHang, boolean autoClearInvalidVoucher) {
        PhieuGiamGia voucher = hoaDon.getPhieuGiamGia();
        if (voucher == null) {
            return BigDecimal.ZERO;
        }

        ResponseObject<?> validation = validateVoucherForInvoice(hoaDon, voucher, tongTienHang);
        if (!validation.isSuccess()) {
            if (autoClearInvalidVoucher) {
                hoaDon.setPhieuGiamGia(null);
            }
            return BigDecimal.ZERO;
        }

        return calculateDiscountValue(voucher, tongTienHang);
    }

    private BigDecimal calculateDiscountValue(PhieuGiamGia voucher, BigDecimal tongTienHang) {
        BigDecimal discount;
        String loaiPhieu = voucher.getLoaiPhieu() == null ? "" : voucher.getLoaiPhieu().trim().toUpperCase();
        if ("PERCENT".equals(loaiPhieu)) {
            discount = tongTienHang.multiply(defaultZero(voucher.getPhanTramGiamGia()))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        } else {
            discount = defaultZero(voucher.getSoTienGiam());
        }

        if (voucher.getGiamToiDa() != null && voucher.getGiamToiDa().compareTo(BigDecimal.ZERO) > 0
                && discount.compareTo(voucher.getGiamToiDa()) > 0) {
            discount = voucher.getGiamToiDa();
        }
        if (discount.compareTo(tongTienHang) > 0) {
            discount = tongTienHang;
        }
        return discount.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : discount;
    }

    private BigDecimal resolveVoucherValue(PhieuGiamGia voucher) {
        return voucher.getPhanTramGiamGia() != null ? voucher.getPhanTramGiamGia() : defaultZero(voucher.getSoTienGiam());
    }

    private BigDecimal resolveCurrentPrice(SanPhamChiTiet sanPhamChiTiet) {
        if (sanPhamChiTiet == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal promotionPrice = productRepository.findCurrentPromotionPrice(sanPhamChiTiet.getId(), LocalDateTime.now());
        return promotionPrice == null ? defaultZero(sanPhamChiTiet.getGiaBan()) : promotionPrice;
    }

    private void updateVoucherUsage(HoaDon hoaDon) {
        if (hoaDon.getPhieuGiamGia() == null || hoaDon.getKhachHang() == null) {
            return;
        }

        PhieuGiamGiaChiTiet detail = voucherDetailRepository
                .findByPhieuGiamGia_IdAndKhachHang_Id(hoaDon.getPhieuGiamGia().getId(), hoaDon.getKhachHang().getId())
                .orElse(null);
        if (detail == null) {
            return;
        }

        detail.setSoLuotSuDung(defaultQuantity(detail.getSoLuotSuDung()) + 1);
        voucherDetailRepository.save(detail);
    }

    private ResponseObject<?> reserveStock(
            SanPhamChiTiet sanPhamChiTiet,
            Integer requestedQuantity,
            HoaDon hoaDon,
            AuthUserPrincipal principal,
            String reason,
            String note
    ) {
        int quantity = defaultQuantity(requestedQuantity);
        if (quantity <= 0) {
            return ResponseObject.errorForward("Số lượng sản phẩm không hợp lệ", HttpStatus.BAD_REQUEST);
        }

        int currentStock = defaultQuantity(sanPhamChiTiet.getSoLuong());
        if (currentStock < quantity) {
            return ResponseObject.errorForward("Sản phẩm không đủ số lượng tồn", HttpStatus.BAD_REQUEST);
        }

        int nextStock = currentStock - quantity;
        sanPhamChiTiet.setSoLuong(nextStock);
        sanPhamChiTiet.setUpdatedBy(principal.getUsername());
        productRepository.save(sanPhamChiTiet);

        createInventoryHistory(
                sanPhamChiTiet,
                currentStock,
                -quantity,
                nextStock,
                hoaDon,
                principal,
                InventoryChangeType.EXPORT,
                reason,
                note
        );

        return ResponseObject.successForward(Boolean.TRUE, "RESERVED");
    }

    private void releaseStock(
            SanPhamChiTiet sanPhamChiTiet,
            Integer releasedQuantity,
            HoaDon hoaDon,
            AuthUserPrincipal principal,
            String reason,
            String note
    ) {
        int quantity = defaultQuantity(releasedQuantity);
        if (quantity <= 0) {
            return;
        }

        int currentStock = defaultQuantity(sanPhamChiTiet.getSoLuong());
        int nextStock = currentStock + quantity;
        sanPhamChiTiet.setSoLuong(nextStock);
        sanPhamChiTiet.setUpdatedBy(principal.getUsername());
        productRepository.save(sanPhamChiTiet);

        createInventoryHistory(
                sanPhamChiTiet,
                currentStock,
                quantity,
                nextStock,
                hoaDon,
                principal,
                InventoryChangeType.IMPORT,
                reason,
                note
        );
    }

    private void createInventoryHistory(
            SanPhamChiTiet sanPhamChiTiet,
            int soLuongTruoc,
            int soLuongThayDoi,
            int soLuongSau,
            HoaDon hoaDon,
            AuthUserPrincipal principal,
            InventoryChangeType changeType,
            String lyDo,
            String ghiChu
    ) {
        TaiKhoan taiKhoan = taiKhoanRepository.findById(principal.getAccountId()).orElse(null);

        LichSuTonKho history = new LichSuTonKho();
        history.setSanPhamChiTiet(sanPhamChiTiet);
        history.setTaiKhoan(taiKhoan);
        history.setMaLichSu(generateInventoryHistoryCode());
        history.setLoaiBienDong(changeType);
        history.setSoLuongTruoc(soLuongTruoc);
        history.setSoLuongThayDoi(soLuongThayDoi);
        history.setSoLuongSau(soLuongSau);
        history.setLyDo(normalize(lyDo));
        history.setMaThamChieu(hoaDon == null ? null : hoaDon.getMaHoaDon());
        history.setGhiChu(normalize(ghiChu));
        history.setTenNguoiThucHien(principal.getDisplayName());
        history.setThoiGianThucHien(LocalDateTime.now());
        history.setCreatedBy(principal.getUsername());
        history.setUpdatedBy(principal.getUsername());
        history.setStatus(EntityStatus.ACTIVE);
        lichSuTonKhoRepository.save(history);
    }

    private void createImeiDaBanIfPossible(HoaDonChiTiet hoaDonChiTiet, AuthUserPrincipal principal) {
        SanPhamChiTiet sanPhamChiTiet = hoaDonChiTiet.getSanPhamChiTiet();
        if (sanPhamChiTiet == null || defaultQuantity(hoaDonChiTiet.getSoLuong()) != 1) {
            return;
        }

        Imei availableImei = imeiRepository.findFirstBySanPhamChiTiet_IdAndStatusOrderByCreatedDateAsc(sanPhamChiTiet.getId(), EntityStatus.ACTIVE)
                .orElse(sanPhamChiTiet.getImei());
        if (availableImei == null) {
            return;
        }

        ImeiDaBan imeiDaBan = new ImeiDaBan();
        imeiDaBan.setMa(generateImeiDaBanCode());
        imeiDaBan.setImei(availableImei.getImei());
        imeiDaBan.setNgayBan(LocalDateTime.now());
        imeiDaBan.setGhiChu("Ban ra tu hoa don " + hoaDonChiTiet.getHoaDon().getMaHoaDon());
        imeiDaBan.setCreatedBy(principal.getUsername());
        imeiDaBan.setUpdatedBy(principal.getUsername());
        imeiDaBan.setStatus(EntityStatus.ACTIVE);
        imeiDaBan = imeiDaBanRepository.save(imeiDaBan);

        hoaDonChiTiet.setImeiDaBan(imeiDaBan);
        hoaDonChiTiet.setUpdatedBy(principal.getUsername());
        hoaDonChiTietRepository.save(hoaDonChiTiet);

        if (availableImei.getSanPhamChiTiet() != null) {
            availableImei.setStatus(EntityStatus.INACTIVE);
            availableImei.setUpdatedBy(principal.getUsername());
            imeiRepository.save(availableImei);
        }
    }

    private NhanVien resolveNhanVien(String nhanVienId) {
        if (!isBlank(nhanVienId)) {
            NhanVien nhanVien = nhanVienRepository.findById(nhanVienId).orElse(null);
            return nhanVien != null && nhanVien.getStatus() == EntityStatus.ACTIVE ? nhanVien : null;
        }

        AuthUserPrincipal principal = AuthContextHolder.getRequired();
        if (principal.getProfileId() != null && !"CUSTOMER".equals(principal.getActorType())) {
            NhanVien nhanVien = nhanVienRepository.findById(principal.getProfileId()).orElse(null);
            if (nhanVien != null) {
                return nhanVien;
            }
        }
        return nhanVienRepository.findByTaiKhoan_Id(principal.getAccountId()).orElse(null);
    }

    private String generateInvoiceCode() {
        return Helper.generateSequentialCode(banHangRepository.findInvoiceCodesByPattern("HD_%"), "HD_", 4);
    }

    private String generateInvoiceDetailCode() {
        return Helper.generateSequentialCode(hoaDonChiTietRepository.findDetailCodesByPattern("HDCT_%"), "HDCT_", 4);
    }

    private String generateInventoryHistoryCode() {
        List<String> codes = lichSuTonKhoRepository.findAll().stream()
                .map(LichSuTonKho::getMaLichSu)
                .toList();
        return Helper.generateSequentialCode(codes, "LSK_", 4);
    }

    private String generateImeiDaBanCode() {
        List<String> codes = imeiDaBanRepository.findAll().stream()
                .map(ImeiDaBan::getMa)
                .toList();
        return Helper.generateSequentialCode(codes, "IMEI_BAN_", 2);
    }

    private String resolveOrderStatus(HoaDon hoaDon) {
        if (hoaDon.getStatus() == EntityStatus.INACTIVE && hoaDon.getNgayThanhToan() == null) {
            return "CANCELLED";
        }
        if (hoaDon.getNgayThanhToan() == null) {
            return "DRAFT";
        }
        return "PAID";
    }

    private int defaultQuantity(Integer quantity) {
        return quantity == null ? 0 : quantity;
    }

    private BigDecimal defaultZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private String normalizeLoaiDon(String loaiDon) {
        if (isBlank(loaiDon)) {
            return LOAI_DON_TAI_QUAY;
        }
        return loaiDon.trim().toUpperCase();
    }

    private String normalize(String value) {
        return isBlank(value) ? null : Helper.replaceManySpaceToOneSpace(value);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String resolveReceiverName(HoaDon hoaDon, ADBanHangCheckoutRequest request) {
        if (!isBlank(request.getTenNguoiNhan())) {
            return Helper.replaceManySpaceToOneSpace(request.getTenNguoiNhan());
        }
        if (!isBlank(hoaDon.getTenNguoiNhan())) {
            return hoaDon.getTenNguoiNhan();
        }
        return hoaDon.getKhachHang() == null ? null : hoaDon.getKhachHang().getTenKhachHang();
    }

    private String resolveReceiverAddress(HoaDon hoaDon, ADBanHangCheckoutRequest request) {
        if (!isBlank(request.getDiaChiNguoiNhan())) {
            return Helper.replaceManySpaceToOneSpace(request.getDiaChiNguoiNhan());
        }
        return hoaDon.getDiaChiNguoiNhan();
    }

    private String resolveReceiverPhone(HoaDon hoaDon, ADBanHangCheckoutRequest request) {
        if (!isBlank(request.getSoDienThoaiNguoiNhan())) {
            return request.getSoDienThoaiNguoiNhan().trim();
        }
        if (!isBlank(hoaDon.getSoDienThoaiNguoiNhan())) {
            return hoaDon.getSoDienThoaiNguoiNhan();
        }
        return hoaDon.getKhachHang() == null ? null : hoaDon.getKhachHang().getSdt();
    }

    private String mergeNote(String currentNote, String appendedNote) {
        String normalizedCurrent = normalize(currentNote);
        String normalizedAppend = normalize(appendedNote);
        if (normalizedAppend == null) {
            return normalizedCurrent;
        }
        if (normalizedCurrent == null) {
            return normalizedAppend;
        }
        return normalizedCurrent + " | " + normalizedAppend;
    }

    private void syncManagedImeiStock(SanPhamChiTiet sanPhamChiTiet, String username) {
        if (sanPhamChiTiet == null || sanPhamChiTiet.getId() == null) {
            return;
        }

        long activeImeiCount = imeiRepository.countBySanPhamChiTiet_IdAndStatus(sanPhamChiTiet.getId(), EntityStatus.ACTIVE);
        sanPhamChiTiet.setSoLuong((int) activeImeiCount);
        sanPhamChiTiet.setImei(imeiRepository.findFirstBySanPhamChiTiet_IdAndStatusOrderByCreatedDateAsc(sanPhamChiTiet.getId(), EntityStatus.ACTIVE).orElse(null));
        sanPhamChiTiet.setUpdatedBy(username);
        productRepository.save(sanPhamChiTiet);
    }

    private static final class PricingSummary {

        private final BigDecimal tongTien;
        private final BigDecimal tongTienSauGiam;

        private PricingSummary(BigDecimal tongTien, BigDecimal tongTienSauGiam) {
            this.tongTien = tongTien;
            this.tongTienSauGiam = tongTienSauGiam;
        }

        public BigDecimal getTongTien() {
            return tongTien;
        }

        public BigDecimal getTongTienSauGiam() {
            return tongTienSauGiam;
        }
    }
}
