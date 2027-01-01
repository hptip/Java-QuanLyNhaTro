package app.model;


// Mỗi đối tượng của lớp này lưu dữ liệu của một nhà cung cấp.
public class NhaCungCap {
    // Mã nhà cung cấp dùng để nhận diện bản ghi.
    private int maNhaCungCap;
    // Lưu tên nhà cung cấp của bản ghi.
    private String tenNhaCungCap;
    // Lưu loại dịch vụ của bản ghi.
    private String loaiDichVu;
    // Điện thoại lưu bằng chuỗi để giữ số 0 ở đầu.
    private String soDienThoai;
    // Lưu địa chỉ của bản ghi.
    private String diaChi;
    // Lưu trạng thái của bản ghi.
    private String trangThai;
    // Lưu ghi chú của bản ghi.
    private String ghiChu;

    // Getter trả về mã nhà cung cấp đang lưu trong đối tượng.
    public int getMaNhaCungCap() {
        return maNhaCungCap;
    }

    // Setter cập nhật mã nhà cung cấp của đối tượng.
    public void setMaNhaCungCap(int maNhaCungCap) {
        this.maNhaCungCap = maNhaCungCap;
    }

    // Getter trả về tên nhà cung cấp đang lưu trong đối tượng.
    public String getTenNhaCungCap() {
        return tenNhaCungCap;
    }

    // Setter cập nhật tên nhà cung cấp của đối tượng.
    public void setTenNhaCungCap(String tenNhaCungCap) {
        this.tenNhaCungCap = tenNhaCungCap;
    }

    // Getter trả về loại dịch vụ đang lưu trong đối tượng.
    public String getLoaiDichVu() {
        return loaiDichVu;
    }

    // Setter cập nhật loại dịch vụ của đối tượng.
    public void setLoaiDichVu(String loaiDichVu) {
        this.loaiDichVu = loaiDichVu;
    }

    // Getter trả về số điện thoại đang lưu trong đối tượng.
    public String getSoDienThoai() {
        return soDienThoai;
    }

    // Setter cập nhật số điện thoại của đối tượng.
    public void setSoDienThoai(String soDienThoai) {
        this.soDienThoai = soDienThoai;
    }

    // Getter trả về địa chỉ đang lưu trong đối tượng.
    public String getDiaChi() {
        return diaChi;
    }

    // Setter cập nhật địa chỉ của đối tượng.
    public void setDiaChi(String diaChi) {
        this.diaChi = diaChi;
    }

    // Getter trả về trạng thái đang lưu trong đối tượng.
    public String getTrangThai() {
        return trangThai;
    }

    // Setter cập nhật trạng thái của đối tượng.
    public void setTrangThai(String trangThai) {
        this.trangThai = trangThai;
    }

    // Getter trả về ghi chú đang lưu trong đối tượng.
    public String getGhiChu() {
        return ghiChu;
    }

    // Setter cập nhật ghi chú của đối tượng.
    public void setGhiChu(String ghiChu) {
        this.ghiChu = ghiChu;
    }
}
