package app.model;


// Mỗi đối tượng của lớp này lưu dữ liệu của một tài sản chung.
public class TaiSan {
    // Mã tài sản dùng để nhận diện bản ghi.
    private int maTaiSan;
    // Lưu tên tài sản của bản ghi.
    private String tenTaiSan;
    // Lưu vị trí của bản ghi.
    private String viTri;
    // Lưu số lượng của bản ghi.
    private int soLuong;
    // Lưu tình trạng của bản ghi.
    private String tinhTrang;
    // Lưu ghi chú của bản ghi.
    private String ghiChu;

    // Getter trả về mã tài sản đang lưu trong đối tượng.
    public int getMaTaiSan() {
        return maTaiSan;
    }

    // Setter cập nhật mã tài sản của đối tượng.
    public void setMaTaiSan(int maTaiSan) {
        this.maTaiSan = maTaiSan;
    }

    // Getter trả về tên tài sản đang lưu trong đối tượng.
    public String getTenTaiSan() {
        return tenTaiSan;
    }

    // Setter cập nhật tên tài sản của đối tượng.
    public void setTenTaiSan(String tenTaiSan) {
        this.tenTaiSan = tenTaiSan;
    }

    // Getter trả về vị trí đang lưu trong đối tượng.
    public String getViTri() {
        return viTri;
    }

    // Setter cập nhật vị trí của đối tượng.
    public void setViTri(String viTri) {
        this.viTri = viTri;
    }

    // Getter trả về số lượng đang lưu trong đối tượng.
    public int getSoLuong() {
        return soLuong;
    }

    // Setter cập nhật số lượng của đối tượng.
    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    // Getter trả về tình trạng đang lưu trong đối tượng.
    public String getTinhTrang() {
        return tinhTrang;
    }

    // Setter cập nhật tình trạng của đối tượng.
    public void setTinhTrang(String tinhTrang) {
        this.tinhTrang = tinhTrang;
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
