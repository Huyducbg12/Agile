# DATN-1 Reference Analysis For DA_BANMAYTINH

## 1. Reference priority

- Reference chinh: `E:\DA_SoLo\DA_ThamKhao\DATN-1`
- Reference phu: `E:\DA_SoLo\DA_ThamKhao\fpl-udpm-confess-poly2`
- Muc tieu ap dung: dua `DA_BANMAYTINH/BE` ve cung tu duy to chuc, flow va coding style cua `DATN-1`, nhung giu domain/table theo ERD cua du an ban may tinh hien tai.

## 2. Phan tich nhanh project C

### 2.1. Source structure

- Package goc: `com.sd20201.datn`
- Tach layer ro:
  - `core/admin`
  - `core/client`
  - `entity`
  - `repository`
  - `infrastructure`
  - `utils`
- Moi module nghiep vu thuong di theo mau:
  - `controller`
  - `service`
  - `service/impl`
  - `repository`
  - `model/request`
  - `model/response`

### 2.2. Coding style

- Dung `ResponseObject` thong nhat response.
- Dung `PageableRequest` + `PageableObject` cho paging/filter.
- Business logic tap trung manh trong service.
- Repository cho list/filter thuong dung projection interface + query JPQL/native.
- Khong su dung MapStruct/mapper framework lam chinh.
- Validation la ket hop:
  - annotation `jakarta.validation`
  - validate thu cong trong service / helper

### 2.3. Init/seed strategy

- C khong dung migration lam co che chinh.
- Bootstrap he thong bang `DBGenerator` (`@PostConstruct`).
- Ngoai ra con co service init du lieu phu tro theo dieu kien DB rong.

### 2.4. Security/auth

- C co login, refresh token, OAuth2 va role flow.
- Tuy nhien phan nay phu thuoc nhieu vao schema `DATN-1`.
- Trong `DA_BANMAYTINH`, huong ap dung truoc mat la:
  - bootstrap role/account bang `DBGenerator`
  - giu du an o trang thai de test API nhanh
  - se mo rong auth/security day du khi schema tai khoan va phan quyen on dinh

## 3. Chuc nang va flow nghiep vu chinh trong C

### 3.1. Product catalog

- Quan ly brand / battery / screen / OS / CPU / GPU / RAM / hard drive / material / color.
- Quan ly product.
- Quan ly product detail / variant.
- Quan ly IMEI theo variant.

Flow chinh:
- Tao lookup property
- Tao product
- Tao product detail / variant
- Them IMEI
- Query list co filter/paging/combobox

### 3.2. Customer

- CRUD khach hang
- Tu dong tao account neu can
- Search/filter/paging
- Phan tich thong ke lich su mua hang

### 3.3. Voucher / discount

- CRUD voucher
- Gan voucher cho tat ca / cho tung khach
- Theo doi khach duoc gan voucher
- Goi y voucher tot nhat theo tong tien don

### 3.4. Ban hang / POS

- Tao hoa don tai quay
- Them san pham vao gio hang hoa don
- Gan IMEI
- Chon khach hang
- Goi y voucher
- Thanh toan

### 3.5. Hoa don

- Tim kiem danh sach hoa don
- Xem chi tiet hoa don
- Cap nhat trang thai hoa don
- Xu ly logic IMEI / voucher / lich su khi doi trang thai

## 4. Cach ap dung sang DA_BANMAYTINH

### 4.1. Phan giu theo C

- Response format: `ResponseObject`
- Paging/filter: `PageableRequest`, `PageableObject`
- Package flow: `core/admin/...`
- Pattern `controller -> service -> repository`
- Projection interface cho danh sach
- `DBGenerator` cho bootstrap role/account/staff
- `MappingConstants` theo cum endpoint lon (`products`, `discounts`, `customers`, `hoa-don`)

### 4.2. Phan giu theo ERD cua DA_BANMAYTINH

- Entity/tables tieng Viet theo schema hien tai:
  - `san_pham`
  - `san_pham_chi_tiet`
  - `thuong_hieu`
  - `phieu_giam_gia`
  - `hoa_don`
  - `khach_hang`
  - ...
- Quan he khoa ngoai va field dat ten theo ERD ban may tinh cua du an nay.
- Audit fields (`created_at`, `updated_at`, `created_by`, `updated_by`) duoc giu lai vi ERD hien tai co.

### 4.3. Phan tai su dung / refactor tu code da co trong target

- Lookup/product/voucher scaffold da tao truoc khong bi bo di ngay.
- Cac module moi duoc bo sung theo naming va flow cua C:
  - `core/admin/customer`
  - `core/admin/hoadon`
- `DBGenerator`, env config, constants va endpoint grouping da duoc refactor de gan C hon.

## 5. Roles va quyen han ap dung cho target

- `QUAN_LY`
  - quan ly danh muc, san pham, voucher, khach hang, hoa don
- `NHAN_VIEN`
  - ban hang, lap hoa don, thao tac khach hang/hoa don theo quyen
- `KHACH_HANG`
  - su dung cho auth/ban hang online o phase sau

## 6. Assumptions / notes

- `cong_ket_noi` duoc giu la mot lookup table vi ERD cho thay `san_pham` co `id_cong_ket_noi`.
- Phase hien tai uu tien khoi CRUD/paging/list/init data theo style C.
- Flow auth/payment/chat/websocket cua C chua duoc port day du sang target trong buoc nay, vi khong phai phan toi can de khoi dong va test ngay domain chinh.
