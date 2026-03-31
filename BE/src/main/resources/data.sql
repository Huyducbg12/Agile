UPDATE imei SET id_san_pham_chi_tiet = NULL;
UPDATE san_pham_chi_tiet SET id_imei = NULL;

DELETE FROM auth_session;
DELETE FROM audit_log;
DELETE FROM lich_su_ton_kho;
DELETE FROM hoa_don_chi_tiet;
DELETE FROM phieu_giam_gia_chi_tiet;
DELETE FROM dot_giam_gia_chi_tiet_san_pham;
DELETE FROM chi_tiet_gio_hang;
DELETE FROM hoa_don;
DELETE FROM imei_da_ban;
DELETE FROM phieu_giam_gia;
DELETE FROM dot_giam_gia;
DELETE FROM gio_hang;
DELETE FROM dia_chi;
DELETE FROM khach_hang;
DELETE FROM nhan_vien;
DELETE FROM tai_khoan;
DELETE FROM phan_quyen;
DELETE FROM imei;
DELETE FROM san_pham_chi_tiet;
DELETE FROM san_pham;
DELETE FROM anh_san_pham;
DELETE FROM mau_sac;
DELETE FROM chat_lieu;
DELETE FROM o_cung;
DELETE FROM ram;
DELETE FROM gpu;
DELETE FROM cpu;
DELETE FROM pin;
DELETE FROM he_dieu_hanh;
DELETE FROM cong_ket_noi;
DELETE FROM man_hinh;
DELETE FROM thuong_hieu;
DELETE FROM hinh_thuc_van_chuyen;

INSERT INTO phan_quyen (id, ma_phan_quyen, quyen_han, mo_ta, trang_thai) VALUES
('00000000-0000-0000-0000-000000000001', 'QUAN_LY', 'QUAN_LY', 'Quan tri he thong', 1),
('00000000-0000-0000-0000-000000000002', 'NHAN_VIEN', 'NHAN_VIEN', 'Nhan vien ban hang', 1),
('00000000-0000-0000-0000-000000000003', 'KHACH_HANG', 'KHACH_HANG', 'Khach hang mua sam', 1);

INSERT INTO tai_khoan (id, id_phan_quyen, ma_tai_khoan, ten_tai_khoan, mat_khau, trang_thai) VALUES
('00000000-0000-0000-0000-000000000011', '00000000-0000-0000-0000-000000000001', 'TK_ADMIN', 'admin', '123456', 1),
('00000000-0000-0000-0000-000000000012', '00000000-0000-0000-0000-000000000002', 'TK_NV01', 'nhanvien01', '123456', 1),
('00000000-0000-0000-0000-000000000013', '00000000-0000-0000-0000-000000000003', 'TK_KH01', 'khachhang01', '123456', 1),
('00000000-0000-0000-0000-000000000014', '00000000-0000-0000-0000-000000000003', 'TK_KH02', 'khachhang02', '123456', 1),
('00000000-0000-0000-0000-000000000015', '00000000-0000-0000-0000-000000000003', 'TK_KH03', 'khachhang03', '123456', 1),
('00000000-0000-0000-0000-000000000016', '00000000-0000-0000-0000-000000000002', 'TK_NV02', 'nhanvien02', '123456', 1);

INSERT INTO nhan_vien (id, id_tai_khoan, ma_nhan_vien, ten_nhan_vien, cccd, ngay_sinh, que_quan, gioi_tinh, email, chuc_vu, tai_khoan_text, mat_khau_text, anh_nhan_vien, so_dien_thoai, trang_thai) VALUES
('00000000-0000-0000-0000-000000000021', '00000000-0000-0000-0000-000000000011', 'NV_ADMIN', 'Nguyen Quan Tri', '001234567890', DATE '1995-01-01', 'Ha Noi', 'NAM', 'admin@banmaytinh.local', 'Quan tri', 'admin', '123456', 'https://example.com/admin.png', '0911111111', 1),
('00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000012', 'NV_BANHANG_01', 'Tran Ban Hang', '001234567891', DATE '1998-06-12', 'Hai Phong', 'NU', 'staff@banmaytinh.local', 'Nhan vien', 'nhanvien01', '123456', 'https://example.com/staff.png', '0922222222', 1),
('00000000-0000-0000-0000-000000000023', '00000000-0000-0000-0000-000000000016', 'NV_BANHANG_02', 'Le Tu Van', '001234567892', DATE '1999-10-30', 'Ho Chi Minh', 'NAM', 'staff2@banmaytinh.local', 'Nhan vien', 'nhanvien02', '123456', 'https://example.com/staff2.png', '0966666666', 1);

INSERT INTO khach_hang (id, id_tai_khoan, ma_khach_hang, ten_khach_hang, email, gioi_tinh, sdt, ngay_sinh, hinh_anh, ghi_chu, trang_thai) VALUES
('00000000-0000-0000-0000-000000000031', '00000000-0000-0000-0000-000000000013', 'KH_0001', 'Le Minh Khach', 'khach1@banmaytinh.local', 'NAM', '0933333333', DATE '2000-04-20', 'https://example.com/customer1.png', 'Khach hang than thiet', 1),
('00000000-0000-0000-0000-000000000032', '00000000-0000-0000-0000-000000000014', 'KH_0002', 'Pham Thi Mua', 'khach2@banmaytinh.local', 'NU', '0944444444', DATE '2001-09-15', 'https://example.com/customer2.png', 'Khach hang mua online', 1),
('00000000-0000-0000-0000-000000000033', '00000000-0000-0000-0000-000000000015', 'KH_0003', 'Do Thanh Vien', 'khach3@banmaytinh.local', 'NAM', '0977777777', DATE '1997-07-07', 'https://example.com/customer3.png', 'Khach hang duoc gan voucher rieng', 1);

INSERT INTO dia_chi (id, id_khach_hang, id_nhan_vien, ma_dia_chi, thanh_pho_tinh, phuong_xa, dia_chi_chi_tiet, trang_thai) VALUES
('00000000-0000-0000-0000-000000000041', '00000000-0000-0000-0000-000000000031', NULL, 'DC_KH_01', 'Ha Noi', 'Cau Giay', 'So 1 Tran Thai Tong', 1),
('00000000-0000-0000-0000-000000000042', '00000000-0000-0000-0000-000000000032', NULL, 'DC_KH_02', 'Da Nang', 'Hai Chau', 'So 9 Nguyen Van Linh', 1),
('00000000-0000-0000-0000-000000000043', NULL, '00000000-0000-0000-0000-000000000022', 'DC_NV_01', 'Hai Phong', 'Le Chan', 'So 12 To Hieu', 1),
('00000000-0000-0000-0000-000000000044', '00000000-0000-0000-0000-000000000033', NULL, 'DC_KH_03', 'Ho Chi Minh', 'Thu Duc', 'So 88 Xa Lo Ha Noi', 1),
('00000000-0000-0000-0000-000000000045', NULL, '00000000-0000-0000-0000-000000000023', 'DC_NV_02', 'Ho Chi Minh', 'Go Vap', 'So 20 Nguyen Van Bao', 1);

INSERT INTO hinh_thuc_van_chuyen (id, ma_hinh_thuc_van_chuyen, ten_hinh_thuc, mo_ta, trang_thai) VALUES
('00000000-0000-0000-0000-000000000051', 'GHTK', 'Giao hang tieu chuan', 'Giao hang noi thanh 2-3 ngay', 1),
('00000000-0000-0000-0000-000000000052', 'FAST', 'Giao hang nhanh', 'Giao trong 24h', 1);

INSERT INTO thuong_hieu (id, ma_thuong_hieu, ten_thuong_hieu, trang_thai) VALUES
('00000000-0000-0000-0000-000000000101', 'ASUS', 'ASUS', 1),
('00000000-0000-0000-0000-000000000102', 'DELL', 'DELL', 1);

INSERT INTO man_hinh (id, ma_man_hinh, ten_man_hinh, kich_thuoc_man_hinh, cong_nghe_man_hinh, chat_lieu_man_hinh, do_phan_giai, tan_so_quet, trang_thai) VALUES
('00000000-0000-0000-0000-000000000111', 'MH_14_FHD', 'Man hinh 14 inch FHD', '14 inch', 'IPS', 'Mat', '1920x1080', '60Hz', 1);

INSERT INTO cong_ket_noi (id, ma_cong_ket_noi, ten_cong_ket_noi, mo_ta, trang_thai) VALUES
('00000000-0000-0000-0000-000000000112', 'USB_C_HDMI', 'USB-C, HDMI, USB-A', 'Day du cong ket noi pho bien', 1);

INSERT INTO he_dieu_hanh (id, ma_he_dieu_hanh, he_dieu_hanh, phien_ban, trang_thai) VALUES
('00000000-0000-0000-0000-000000000113', 'WIN11', 'Windows', '11 Home', 1);

INSERT INTO pin (id, ma_pin, hang_pin, ten_pin, cong_nghe_sac, dung_luong_pin, ghi_chu, trang_thai) VALUES
('00000000-0000-0000-0000-000000000114', 'PIN_50WH', 'ASUS', 'Pin 50Wh', 'Sac nhanh', '50Wh', 'Pin laptop van phong', 1);

INSERT INTO cpu (id, ma_cpu, dong_cpu, hang_cpu, ten_cpu, the_he, nam_ra_mat, ghi_chu, trang_thai) VALUES
('00000000-0000-0000-0000-000000000115', 'I5_13420H', 'Core i5', 'Intel', 'Intel Core i5-13420H', 'Gen 13', 2023, 'CPU pho bien tam trung', 1);

INSERT INTO gpu (id, ma_gpu, dong_gpu, hang_gpu, ten_gpu, the_he, nam_ra_mat, mau_gpu, ghi_chu, trang_thai) VALUES
('00000000-0000-0000-0000-000000000116', 'RTX2050', 'RTX', 'NVIDIA', 'NVIDIA RTX 2050', 'Ada', 2023, 'Den', 'GPU do hoa tam trung', 1);

INSERT INTO ram (id, ma_ram, ten_ram, thuong_hieu, loai_ram, dung_luong, toc_do_bus, so_khe, mo_ta, trang_thai) VALUES
('00000000-0000-0000-0000-000000000117', 'RAM16_DDR5', 'RAM 16GB DDR5', 'Kingston', 'DDR5', '16GB', '5200MHz', 2, 'RAM laptop 16GB', 1);

INSERT INTO o_cung (id, ma_o_cung, ten_o_cung, thuong_hieu, loai_o_cung, kieu_ket_noi, dung_luong, toc_do_doc, toc_do_ghi, bo_nho_dem, kich_thuoc, mo_ta, trang_thai) VALUES
('00000000-0000-0000-0000-000000000118', 'SSD512_NVME', 'SSD 512GB NVMe', 'WD', 'SSD', 'NVMe', '512GB', '3500MB/s', '2800MB/s', '512MB', 'M.2 2280', 'O cung toc do cao', 1);

INSERT INTO chat_lieu (id, ma_chat_lieu, chat_lieu_vo_tren, chat_lieu_vo_duoi, chat_lieu_ban_phim, trang_thai) VALUES
('00000000-0000-0000-0000-000000000119', 'CL_NHUA_NHOM', 'Nhua', 'Nhua', 'Nhua gia kim', 1);

INSERT INTO mau_sac (id, ma_mau_sac, ten_mau_sac, trang_thai) VALUES
('00000000-0000-0000-0000-000000000120', 'GRAY', 'Xam', 1);

INSERT INTO anh_san_pham (id, ma_anh_san_pham, thu_tu, duong_dan_anh, trang_thai) VALUES
('00000000-0000-0000-0000-000000000121', 'IMG_SP_01', 1, 'https://example.com/asus-vivobook.png', 1);

INSERT INTO imei (id, ma, imei, trang_thai) VALUES
('00000000-0000-0000-0000-000000000122', 'IMEI_01', '356789123456789', 1),
('00000000-0000-0000-0000-000000000123', 'IMEI_02', '356789123456780', 1);

INSERT INTO san_pham (id, id_man_hinh, id_thuong_hieu, id_pin, id_cong_ket_noi, id_he_dieu_hanh, ten_san_pham, ma, trang_thai) VALUES
('00000000-0000-0000-0000-000000000131', '00000000-0000-0000-0000-000000000111', '00000000-0000-0000-0000-000000000101', '00000000-0000-0000-0000-000000000114', '00000000-0000-0000-0000-000000000112', '00000000-0000-0000-0000-000000000113', 'ASUS Vivobook 14', 'SP_ASUS_VIVOBOOK_14', 1);

INSERT INTO san_pham_chi_tiet (id, id_san_pham, id_imei, id_anh_san_pham, id_mau_sac, id_ram, id_o_cung, id_chat_lieu, id_gpu, id_cpu, ma, gia_ban, so_luong, ghi_chu, trang_thai) VALUES
('00000000-0000-0000-0000-000000000141', '00000000-0000-0000-0000-000000000131', '00000000-0000-0000-0000-000000000122', '00000000-0000-0000-0000-000000000121', '00000000-0000-0000-0000-000000000120', '00000000-0000-0000-0000-000000000117', '00000000-0000-0000-0000-000000000118', '00000000-0000-0000-0000-000000000119', '00000000-0000-0000-0000-000000000116', '00000000-0000-0000-0000-000000000115', 'SPCT_ASUS_01', 18990000.00, 5, 'Cau hinh laptop demo', 1),
('00000000-0000-0000-0000-000000000142', '00000000-0000-0000-0000-000000000131', '00000000-0000-0000-0000-000000000123', '00000000-0000-0000-0000-000000000121', '00000000-0000-0000-0000-000000000120', '00000000-0000-0000-0000-000000000117', '00000000-0000-0000-0000-000000000118', '00000000-0000-0000-0000-000000000119', '00000000-0000-0000-0000-000000000116', '00000000-0000-0000-0000-000000000115', 'SPCT_ASUS_02', 19490000.00, 3, 'Cau hinh laptop demo 2', 1);

UPDATE imei SET id_san_pham_chi_tiet = '00000000-0000-0000-0000-000000000141' WHERE id = '00000000-0000-0000-0000-000000000122';
UPDATE imei SET id_san_pham_chi_tiet = '00000000-0000-0000-0000-000000000142' WHERE id = '00000000-0000-0000-0000-000000000123';

INSERT INTO imei (id, ma, imei, id_san_pham_chi_tiet, trang_thai) VALUES
('00000000-0000-0000-0000-000000000124', 'IMEI_03', '356789123456781', '00000000-0000-0000-0000-000000000141', 1),
('00000000-0000-0000-0000-000000000125', 'IMEI_04', '356789123456782', '00000000-0000-0000-0000-000000000141', 1),
('00000000-0000-0000-0000-000000000126', 'IMEI_05', '356789123456783', '00000000-0000-0000-0000-000000000141', 1),
('00000000-0000-0000-0000-000000000127', 'IMEI_06', '356789123456784', '00000000-0000-0000-0000-000000000141', 1),
('00000000-0000-0000-0000-000000000128', 'IMEI_07', '356789123456785', '00000000-0000-0000-0000-000000000142', 1),
('00000000-0000-0000-0000-000000000129', 'IMEI_08', '356789123456786', '00000000-0000-0000-0000-000000000142', 1);

INSERT INTO gio_hang (id, id_khach_hang, ma_gio_hang, ghi_chu, trang_thai) VALUES
('00000000-0000-0000-0000-000000000151', '00000000-0000-0000-0000-000000000031', 'GH_KH_01', 'Gio hang demo', 1);

INSERT INTO chi_tiet_gio_hang (id, id_gio_hang, id_san_pham_chi_tiet, ma_chi_tiet_gio_hang, so_luong, trang_thai) VALUES
('00000000-0000-0000-0000-000000000152', '00000000-0000-0000-0000-000000000151', '00000000-0000-0000-0000-000000000141', 'CTGH_01', 1, 1);

INSERT INTO dot_giam_gia (id, ma_dot_giam_gia, ten_dot_giam_gia, phan_tram_giam_gia, ngay_bat_dau, ngay_ket_thuc, ghi_chu, trang_thai) VALUES
('00000000-0000-0000-0000-000000000161', 'DOT_TET_2026', 'Dot giam gia Tet 2026', 10.00, TIMESTAMP '2026-01-01 00:00:00', TIMESTAMP '2026-01-31 23:59:59', 'Giam gia dau nam', 1),
('00000000-0000-0000-0000-000000000163', 'DOT_HE_2026', 'Dot giam gia he 2026', 8.00, TIMESTAMP '2026-06-01 00:00:00', TIMESTAMP '2026-06-30 23:59:59', 'Giam gia toan bo san pham he', 1);

INSERT INTO dot_giam_gia_chi_tiet_san_pham (id, id_san_pham_chi_tiet, id_dot_giam_gia, ma_dot_giam_gia_chi_tiet, gia_truoc_khi_giam, gia_sau_khi_giam, ghi_chu, trang_thai) VALUES
('00000000-0000-0000-0000-000000000162', '00000000-0000-0000-0000-000000000141', '00000000-0000-0000-0000-000000000161', 'CTDOT_01', 18990000.00, 17091000.00, 'Gia sau giam 10 phan tram', 1),
('00000000-0000-0000-0000-000000000164', '00000000-0000-0000-0000-000000000141', '00000000-0000-0000-0000-000000000163', 'CTDOT_02', 18990000.00, 17470800.00, 'Ap dung he cho SPCT 01', 1),
('00000000-0000-0000-0000-000000000165', '00000000-0000-0000-0000-000000000142', '00000000-0000-0000-0000-000000000163', 'CTDOT_03', 19490000.00, 17930800.00, 'Ap dung he cho SPCT 02', 1);

INSERT INTO phieu_giam_gia (id, ma_phieu_giam_gia, ten_phieu, loai_phieu, phan_tram_giam_gia, so_tien_giam, giam_toi_da, ngay_bat_dau, ngay_ket_thuc, ghi_chu, trang_thai) VALUES
('00000000-0000-0000-0000-000000000171', 'PGG_KH_10', 'Voucher giam 10 phan tram', 'PERCENT', 10.00, NULL, 1500000.00, TIMESTAMP '2026-01-01 00:00:00', TIMESTAMP '2026-12-31 23:59:59', 'Voucher cong khai cho tat ca khach hang', 1),
('00000000-0000-0000-0000-000000000173', 'PGG_PRIVATE_01', 'Voucher khach hang than thiet', 'FIXED_AMOUNT', NULL, 500000.00, 500000.00, TIMESTAMP '2026-03-01 00:00:00', TIMESTAMP '2026-12-31 23:59:59', 'Voucher gan rieng cho nhieu khach hang', 1);

INSERT INTO phieu_giam_gia_chi_tiet (id, id_phieu_giam_gia, id_khach_hang, ma_phieu_giam_gia_chi_tiet, so_luot_su_dung, ghi_chu, trang_thai) VALUES
('00000000-0000-0000-0000-000000000172', '00000000-0000-0000-0000-000000000173', '00000000-0000-0000-0000-000000000031', 'PGGCT_01', 1, 'Voucher cap cho khach hang 1', 1),
('00000000-0000-0000-0000-000000000174', '00000000-0000-0000-0000-000000000173', '00000000-0000-0000-0000-000000000032', 'PGGCT_02', 0, 'Voucher cap cho khach hang 2', 1),
('00000000-0000-0000-0000-000000000175', '00000000-0000-0000-0000-000000000173', '00000000-0000-0000-0000-000000000033', 'PGGCT_03', 0, 'Voucher cap cho khach hang 3', 1);

INSERT INTO hoa_don (id, id_nhan_vien, id_phieu_giam_gia, id_khach_hang, id_hinh_thuc_van_chuyen, ma_hoa_don, loai_don, phi_van_chuyen, tong_tien, tong_tien_sau_giam, ten_nguoi_nhan, dia_chi_nguoi_nhan, so_dien_thoai_nguoi_nhan, ngay_thanh_toan, ghi_chu, trang_thai) VALUES
('00000000-0000-0000-0000-000000000181', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000171', '00000000-0000-0000-0000-000000000031', '00000000-0000-0000-0000-000000000051', 'HD_0001', 'ONLINE', 30000.00, 18990000.00, 17121000.00, 'Le Minh Khach', 'So 1 Tran Thai Tong, Cau Giay, Ha Noi', '0933333333', TIMESTAMP '2026-02-05 10:00:00', 'Hoa don demo', 1);

INSERT INTO imei_da_ban (id, ma, imei, ngay_ban, ghi_chu, trang_thai) VALUES
('00000000-0000-0000-0000-000000000182', 'IMEI_BAN_01', '356789123456789', TIMESTAMP '2026-02-05 10:00:00', 'IMEI da ban cho hoa don demo', 1);

INSERT INTO hoa_don_chi_tiet (id, id_hoa_don, id_imei_da_ban, id_san_pham_chi_tiet, ma_hoa_don_chi_tiet, gia, so_luong, tong_tien, ghi_chu, trang_thai) VALUES
('00000000-0000-0000-0000-000000000183', '00000000-0000-0000-0000-000000000181', '00000000-0000-0000-0000-000000000182', '00000000-0000-0000-0000-000000000141', 'HDCT_0001', 18990000.00, 1, 18990000.00, 'Chi tiet hoa don demo', 1);

INSERT INTO audit_log (id, id_tai_khoan, actor_username, actor_role, action_name, http_method, endpoint, ip_address, status_code, note, action_at, trang_thai) VALUES
('00000000-0000-0000-0000-000000000191', '00000000-0000-0000-0000-000000000011', 'admin', 'QUAN_LY', 'LOGIN_SUCCESS', 'POST', '/api/v1/login', '127.0.0.1', 200, 'Dang nhap thanh cong', TIMESTAMP '2026-03-20 08:00:00', 1),
('00000000-0000-0000-0000-000000000192', '00000000-0000-0000-0000-000000000011', 'admin', 'QUAN_LY', 'CREATE_OR_UPDATE', 'POST', '/api/v1/admin/discounts/voucher/add-update', '127.0.0.1', 200, 'Them voucher demo', TIMESTAMP '2026-03-20 08:15:00', 1);

INSERT INTO lich_su_ton_kho (id, id_san_pham_chi_tiet, id_tai_khoan, ma_lich_su, loai_bien_dong, so_luong_truoc, so_luong_thay_doi, so_luong_sau, ly_do, ma_tham_chieu, ghi_chu, ten_nguoi_thuc_hien, thoi_gian_thuc_hien, trang_thai) VALUES
('00000000-0000-0000-0000-000000000193', '00000000-0000-0000-0000-000000000141', '00000000-0000-0000-0000-000000000011', 'LSK_0001', 'IMPORT', 0, 5, 5, 'Nhap kho ban dau', 'PN_0001', 'Tao du lieu demo', 'Nguyen Quan Tri', TIMESTAMP '2026-03-18 09:00:00', 1),
('00000000-0000-0000-0000-000000000194', '00000000-0000-0000-0000-000000000142', '00000000-0000-0000-0000-000000000011', 'LSK_0002', 'IMPORT', 0, 3, 3, 'Nhap kho ban dau', 'PN_0002', 'Tao du lieu demo', 'Nguyen Quan Tri', TIMESTAMP '2026-03-18 09:15:00', 1);

INSERT INTO hoa_don (id, id_nhan_vien, id_phieu_giam_gia, id_khach_hang, id_hinh_thuc_van_chuyen, ma_hoa_don, loai_don, phi_van_chuyen, tong_tien, tong_tien_sau_giam, ten_nguoi_nhan, dia_chi_nguoi_nhan, so_dien_thoai_nguoi_nhan, ngay_thanh_toan, ghi_chu, trang_thai) VALUES
('00000000-0000-0000-0000-000000000195', '00000000-0000-0000-0000-000000000022', '00000000-0000-0000-0000-000000000173', '00000000-0000-0000-0000-000000000031', NULL, 'HD_0002', 'TAI_QUAY', 0.00, 18990000.00, 18490000.00, 'Le Minh Khach', NULL, '0933333333', NULL, 'Hoa don nhap POS demo', 1),
('00000000-0000-0000-0000-000000000197', '00000000-0000-0000-0000-000000000023', NULL, NULL, NULL, 'HD_0003', 'TAI_QUAY', 0.00, 0.00, 0.00, NULL, NULL, NULL, NULL, 'Hoa don da huy de test FE admin', 0);

INSERT INTO hoa_don_chi_tiet (id, id_hoa_don, id_imei_da_ban, id_san_pham_chi_tiet, ma_hoa_don_chi_tiet, gia, so_luong, tong_tien, ghi_chu, trang_thai) VALUES
('00000000-0000-0000-0000-000000000196', '00000000-0000-0000-0000-000000000195', NULL, '00000000-0000-0000-0000-000000000141', 'HDCT_0002', 18990000.00, 1, 18990000.00, 'Dong san pham cho hoa don nhap', 1);
