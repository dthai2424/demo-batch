package batch.demo4;

public class AttendanceDTO {
    private String no;       // Cột 1
    private String id;       // Cột 2 (EMPxxx)
    private String name;     // Cột 3
    private String email;    // Cột 4
    private String timeIn;   // Cột 5
    private String timeOut;  // Cột 6

    // Getter và Setter (Bắt buộc phải có để Batch tự gán dữ liệu)
    public String getNo() { return no; }
    public void setNo(String no) { this.no = no; }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTimeIn() { return timeIn; }
    public void setTimeIn(String timeIn) { this.timeIn = timeIn; }

    public String getTimeOut() { return timeOut; }
    public void setTimeOut(String timeOut) { this.timeOut = timeOut; }
}