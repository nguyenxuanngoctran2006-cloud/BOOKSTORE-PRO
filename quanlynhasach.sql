-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Máy chủ: 127.0.0.1
-- Thời gian đã tạo: Th5 12, 2026 lúc 03:00 PM
-- Phiên bản máy phục vụ: 10.4.32-MariaDB
-- Phiên bản PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Cơ sở dữ liệu: `quanlynhasach`
--

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `chitiethoadon`
--

CREATE TABLE `chitiethoadon` (
  `MaHD` varchar(10) NOT NULL,
  `MaSach` varchar(10) NOT NULL,
  `SoLuong` int(11) DEFAULT NULL,
  `DonGia` decimal(20,0) DEFAULT NULL,
  `ThanhTien` decimal(20,0) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `chitiethoadon`
--

INSERT INTO `chitiethoadon` (`MaHD`, `MaSach`, `SoLuong`, `DonGia`, `ThanhTien`) VALUES
('HD001', 'S006', 2, 55000, 110000),
('HD001', 'S011', 1, 99000, 99000),
('HD002', 'S008', 1, 80000, 80000),
('HD003', 'S003', 3, 110000, 330000),
('HD004', 'S002', 2, 85000, 170000),
('HD004', 'S006', 1, 55000, 55000),
('HD005', 'S008', 2, 80000, 160000),
('HD006', 'S001', 2, 120000, 240000),
('HD007', 'S002', 42, 85000, 3570000),
('HD008', 'S002', 20, 85000, 1700000);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `hoadon`
--

CREATE TABLE `hoadon` (
  `MaHD` varchar(10) NOT NULL,
  `MaKH` varchar(10) DEFAULT NULL,
  `MaNV` varchar(10) DEFAULT NULL,
  `NgayLap` date DEFAULT NULL,
  `TongTien` decimal(20,0) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `hoadon`
--

INSERT INTO `hoadon` (`MaHD`, `MaKH`, `MaNV`, `NgayLap`, `TongTien`) VALUES
('HD001', 'KH011', 'NV001', '2026-04-26', 209000),
('HD002', 'KH000', 'NV001', '2026-04-26', 80000),
('HD003', 'KH012', 'NV001', '2026-04-27', 330000),
('HD004', 'KH012', 'NV001', '2026-04-28', 225000),
('HD005', 'KH000', 'NV001', '2026-04-28', 160000),
('HD006', 'KH000', 'NV002', '2026-04-28', 240000),
('HD007', 'KH012', 'NV002', '2026-04-28', 3570000),
('HD008', 'KH000', 'NV002', '2026-05-12', 1700000);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `khachhang`
--

CREATE TABLE `khachhang` (
  `MaKH` varchar(10) NOT NULL,
  `TenKH` varchar(100) DEFAULT NULL,
  `SDT` varchar(15) DEFAULT NULL,
  `DiaChi` varchar(200) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `khachhang`
--

INSERT INTO `khachhang` (`MaKH`, `TenKH`, `SDT`, `DiaChi`) VALUES
('KH000', 'Khách vãng lai', '0', NULL),
('KH001', 'Nguyễn Văn Anh', '0912345678', '123 Đường Láng, Hà Nội'),
('KH002', 'Trần Thị Mỹ Linh', '0987654321', '45 Lê Lợi, Quận 1, TP.HCM'),
('KH003', 'Lê Hoàng Nam', '0905123456', '78 Nguyễn Huệ, Đà Nẵng'),
('KH004', 'Phạm Minh Tuấn', '0944888999', '12 Cách Mạng Tháng 8, Cần Thơ'),
('KH005', 'Hoàng Thanh Trúc', '0333222111', '88 Trần Hưng Đạo, Hải Phòng'),
('KH006', 'Đỗ Duy Mạnh', '0977123123', '56 Phan Châu Trinh, Huế'),
('KH007', 'Vũ Phương Thảo', '0866555444', '22 Lý Tự Trọng, Nha Trang'),
('KH008', 'Bùi Anh Đức', '0911000222', '101 Quang Trung, Vinh'),
('KH009', 'Ngô Bảo Châu', '0922333444', '34 Điện Biên Phủ, Đà Lạt'),
('KH010', 'Đặng Thu Thảo', '0933777888', '15 Hai Bà Trưng, Vũng Tàu'),
('KH011', 'Trịnh Nhân Tâm', '0123456789', '111 Tôn Đức Thắng, Đà Nẵng'),
('KH012', 'Hoảng Bảo Nguyên', '0234567890', '123 Nguyễn Huệ, Huế');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `nhanvien`
--

CREATE TABLE `nhanvien` (
  `MaNV` varchar(10) NOT NULL,
  `TenNV` varchar(100) DEFAULT NULL,
  `SDT` varchar(15) DEFAULT NULL,
  `ChucVu` varchar(50) DEFAULT NULL,
  `Luong` decimal(20,0) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `nhanvien`
--

INSERT INTO `nhanvien` (`MaNV`, `TenNV`, `SDT`, `ChucVu`, `Luong`) VALUES
('NV001', 'Nguyen Van A', '0123456789', 'Admin', 10000000),
('NV002', 'Lê Thị Thu Thủy', '0912345679', 'Quản lý', 15000000),
('NV003', 'Trần Hoà Bình', '0987654322', 'Nhân viên bán hàng', 8000000),
('NV004', 'Phạm Minh Đức', '0905123457', 'Nhân viên kho', 8500000),
('NV005', 'Vũ Tuyết Mai', '0944888990', 'Kế toán', 12000000),
('NV006', 'Nguyễn Hoàng Long', '0333222112', 'Bảo vệ', 7000000),
('NV007', 'Đặng Hồng Nhung', '0977123124', 'Nhân viên bán hàng', 8000000),
('NV008', 'Bùi Xuân Phái', '0866555445', 'Nhân viên kho', 8500000),
('NV009', 'Lương Thế Vinh', '0911000223', 'Quản lý kỹ thuật', 14000000),
('NV010', 'Ngô Thanh Vân', '0922333445', 'Nhân viên bán hàng', 8000000),
('NV011', 'Trịnh Công Sơn', '0933777889', 'Tạp vụ', 6500000);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `nhaxuatban`
--

CREATE TABLE `nhaxuatban` (
  `MaNXB` varchar(10) NOT NULL,
  `TenNXB` varchar(100) DEFAULT NULL,
  `DiaChi` varchar(200) DEFAULT NULL,
  `SDT` varchar(15) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `nhaxuatban`
--

INSERT INTO `nhaxuatban` (`MaNXB`, `TenNXB`, `DiaChi`, `SDT`) VALUES
('NXB001', 'Kim Đồng', 'Hà Nội', '0123456789'),
('NXB002', 'NXB Trẻ', 'TP.HCM', '0987654321'),
('NXB003', 'NXB Giáo Dục', 'Hà Nội', '0243825017'),
('NXB004', 'Phụ nữ', 'Hà Nội', '0243942833'),
('NXB005', 'Ngọc Trân', 'Đà Nẵng', '0817278613');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `phieunhap`
--

CREATE TABLE `phieunhap` (
  `MaPN` varchar(10) NOT NULL,
  `MaSach` varchar(10) DEFAULT NULL,
  `SoLuongNhap` int(11) DEFAULT NULL,
  `NgayNhap` date DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `phieunhap`
--

INSERT INTO `phieunhap` (`MaPN`, `MaSach`, `SoLuongNhap`, `NgayNhap`) VALUES
('PN001', 'S001', 50, '2026-04-20'),
('PN002', 'S002', 30, '2026-04-21'),
('PN003', 'S003', 100, '2026-04-22'),
('PN004', 'S001', 20, '2026-04-23'),
('PN005', 'S004', 45, '2026-04-24'),
('PN006', 'S005', 60, '2026-04-25'),
('PN007', 'S002', 15, '2026-04-25'),
('PN008', 'S006', 80, '2026-04-26'),
('PN009', 'S007', 40, '2026-04-26'),
('PN010', 'S003', 25, '2026-04-26'),
('PN011', 'S002', 20, '2026-04-26'),
('PN012', 'S001', 10, '2026-04-26'),
('PN013', 'S003', 10, '2026-04-26'),
('PN014', 'S006', 10, '2026-04-27'),
('PN015', 'S002', 20, '2026-04-28');

--
-- Bẫy `phieunhap`
--
DELIMITER $$
CREATE TRIGGER `sau_khi_nhap_hang` AFTER INSERT ON `phieunhap` FOR EACH ROW BEGIN
    UPDATE sach 
    SET SoLuong = SoLuong + NEW.SoLuongNhap
    WHERE MaSach = NEW.MaSach;
END
$$
DELIMITER ;

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `sach`
--

CREATE TABLE `sach` (
  `MaSach` varchar(10) NOT NULL,
  `TenSach` varchar(150) DEFAULT NULL,
  `TacGia` varchar(100) DEFAULT NULL,
  `GiaNhap` decimal(20,0) DEFAULT NULL,
  `GiaBan` decimal(20,0) DEFAULT NULL,
  `SoLuong` int(11) DEFAULT NULL,
  `NamXuatBan` int(11) DEFAULT NULL,
  `MaTL` varchar(10) DEFAULT NULL,
  `MaNXB` varchar(10) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `sach`
--

INSERT INTO `sach` (`MaSach`, `TenSach`, `TacGia`, `GiaNhap`, `GiaBan`, `SoLuong`, `NamXuatBan`, `MaTL`, `MaNXB`) VALUES
('S001', 'Năm tháng thanh xuân', 'Nguyễn Trân', 80000, 120000, 166, 2006, 'TL001', 'NXB001'),
('S002', 'Nhà Giả Kim', 'Paulo Coelho', 60000, 85000, 5, 2020, 'TL001', 'NXB002'),
('S003', 'Mắt Biếc', 'Nguyễn Nhật Ánh', 75000, 110000, 126, 2019, 'TL001', 'NXB002'),
('S004', 'Đắc Nhân Tâm', 'Dale Carnegie', 65000, 95000, 100, 2021, 'TL002', 'NXB002'),
('S005', 'Cha Giàu Cha Nghèo', 'Robert Kiyosaki', 95000, 145000, 80, 2018, 'TL003', 'NXB002'),
('S006', 'Dế Mèn Phiêu Lưu Ký', 'Tô Hoài', 40000, 55000, 205, 2021, 'TL001', 'NXB001'),
('S007', 'Tiếng Anh Ma Thuật', 'Woo Bo Hyun', 120000, 180000, 29, 2022, 'TL004', 'NXB003'),
('S008', 'Khéo Ăn Khéo Nói', 'Trác Nhã', 55000, 80000, 147, 2020, 'TL002', 'NXB004'),
('S009', 'Kinh Tế Học Hài Hước', 'Steven Levitt', 110000, 165000, 45, 2017, 'TL003', 'NXB002'),
('S010', 'Ngữ Pháp Tiếng Anh', 'Mai Lan Hương', 85000, 120000, 60, 2023, 'TL004', 'NXB003'),
('S011', 'Cho Tôi Xin Một Vé Đi Tuổi Thơ', 'Nguyễn Nhật Ánh', 70000, 99000, 84, 2018, 'TL001', 'NXB002');

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `taikhoan`
--

CREATE TABLE `taikhoan` (
  `TenDangNhap` varchar(50) NOT NULL,
  `MatKhau` varchar(50) DEFAULT NULL,
  `MaNV` varchar(10) DEFAULT NULL,
  `VaiTro` varchar(20) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `taikhoan`
--

INSERT INTO `taikhoan` (`TenDangNhap`, `MatKhau`, `MaNV`, `VaiTro`) VALUES
('admin', '123456', 'NV001', NULL),
('nv002', '123456', 'NV002', NULL),
('nv003', '123456', 'NV003', NULL),
('nv004', '123456', 'NV004', NULL),
('nv005', '123456', 'NV005', NULL),
('nv006', '123456', 'NV006', NULL),
('nv007', '123456', 'NV007', NULL),
('nv008', '123456', 'NV008', NULL),
('nv009', '123456', 'NV009', NULL),
('nv010', '123456', 'NV010', NULL),
('nv011', '123456', 'NV011', NULL);

-- --------------------------------------------------------

--
-- Cấu trúc bảng cho bảng `theloai`
--

CREATE TABLE `theloai` (
  `MaTL` varchar(10) NOT NULL,
  `TenTL` varchar(100) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Đang đổ dữ liệu cho bảng `theloai`
--

INSERT INTO `theloai` (`MaTL`, `TenTL`) VALUES
('TL001', 'Tiểu thuyết'),
('TL002', 'Kỹ năng'),
('TL003', 'Kinh tế'),
('TL004', 'Ngoại ngữ'),
('TL005', 'Hành động');

--
-- Chỉ mục cho các bảng đã đổ
--

--
-- Chỉ mục cho bảng `chitiethoadon`
--
ALTER TABLE `chitiethoadon`
  ADD PRIMARY KEY (`MaHD`,`MaSach`),
  ADD KEY `chitiethoadon_ibfk_2` (`MaSach`);

--
-- Chỉ mục cho bảng `hoadon`
--
ALTER TABLE `hoadon`
  ADD PRIMARY KEY (`MaHD`),
  ADD KEY `MaKH` (`MaKH`),
  ADD KEY `hoadon_ibfk_2` (`MaNV`);

--
-- Chỉ mục cho bảng `khachhang`
--
ALTER TABLE `khachhang`
  ADD PRIMARY KEY (`MaKH`);

--
-- Chỉ mục cho bảng `nhanvien`
--
ALTER TABLE `nhanvien`
  ADD PRIMARY KEY (`MaNV`);

--
-- Chỉ mục cho bảng `nhaxuatban`
--
ALTER TABLE `nhaxuatban`
  ADD PRIMARY KEY (`MaNXB`);

--
-- Chỉ mục cho bảng `phieunhap`
--
ALTER TABLE `phieunhap`
  ADD PRIMARY KEY (`MaPN`),
  ADD KEY `phieunhap_ibfk_1` (`MaSach`);

--
-- Chỉ mục cho bảng `sach`
--
ALTER TABLE `sach`
  ADD PRIMARY KEY (`MaSach`),
  ADD KEY `sach_ibfk_1` (`MaTL`),
  ADD KEY `sach_ibfk_2` (`MaNXB`);

--
-- Chỉ mục cho bảng `taikhoan`
--
ALTER TABLE `taikhoan`
  ADD PRIMARY KEY (`TenDangNhap`),
  ADD KEY `taikhoan_ibfk_1` (`MaNV`);

--
-- Chỉ mục cho bảng `theloai`
--
ALTER TABLE `theloai`
  ADD PRIMARY KEY (`MaTL`);

--
-- Các ràng buộc cho các bảng đã đổ
--

--
-- Các ràng buộc cho bảng `chitiethoadon`
--
ALTER TABLE `chitiethoadon`
  ADD CONSTRAINT `chitiethoadon_ibfk_1` FOREIGN KEY (`MaHD`) REFERENCES `hoadon` (`MaHD`),
  ADD CONSTRAINT `chitiethoadon_ibfk_2` FOREIGN KEY (`MaSach`) REFERENCES `sach` (`MaSach`);

--
-- Các ràng buộc cho bảng `hoadon`
--
ALTER TABLE `hoadon`
  ADD CONSTRAINT `hoadon_ibfk_1` FOREIGN KEY (`MaKH`) REFERENCES `khachhang` (`MaKH`),
  ADD CONSTRAINT `hoadon_ibfk_2` FOREIGN KEY (`MaNV`) REFERENCES `nhanvien` (`MaNV`);

--
-- Các ràng buộc cho bảng `phieunhap`
--
ALTER TABLE `phieunhap`
  ADD CONSTRAINT `phieunhap_ibfk_1` FOREIGN KEY (`MaSach`) REFERENCES `sach` (`MaSach`);

--
-- Các ràng buộc cho bảng `sach`
--
ALTER TABLE `sach`
  ADD CONSTRAINT `sach_ibfk_1` FOREIGN KEY (`MaTL`) REFERENCES `theloai` (`MaTL`),
  ADD CONSTRAINT `sach_ibfk_2` FOREIGN KEY (`MaNXB`) REFERENCES `nhaxuatban` (`MaNXB`);

--
-- Các ràng buộc cho bảng `taikhoan`
--
ALTER TABLE `taikhoan`
  ADD CONSTRAINT `taikhoan_ibfk_1` FOREIGN KEY (`MaNV`) REFERENCES `nhanvien` (`MaNV`);
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
