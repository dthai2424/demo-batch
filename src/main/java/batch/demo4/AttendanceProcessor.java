package batch.demo4;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class AttendanceProcessor implements ItemProcessor<AttendanceDTO, AttendanceDTO> {

    @Override
    public AttendanceDTO process(AttendanceDTO item) throws Exception {
        String name = item.getName();

        // 1. Giữ nguyên logic check lỗi của bạn
        if (name != null) {
            for (int i = 0; i < name.length(); i++) {
                if (name.charAt(i) == '!') {
                    // Ném lỗi kèm ID để dễ debug xem nhân viên nào bị sai
                    throw new IllegalArgumentException("LOI NE~~~~~~~~~ tai ID: " + item.getId());
                }
            }

            // 2. Logic viết hoa tên
            item.setName(name.toUpperCase());
        }

        // Trả về đối tượng đã xử lý để Writer ghi xuống DB
        return item;
    }
}