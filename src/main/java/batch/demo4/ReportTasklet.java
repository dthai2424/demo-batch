package batch.demo4;

import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.batch.core.StepContribution;
import org.springframework.batch.core.scope.context.ChunkContext;
import org.springframework.batch.core.step.tasklet.Tasklet;
import org.springframework.batch.repeat.RepeatStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ReportTasklet implements Tasklet {

    @Autowired
    private JdbcTemplate jdbcTemplate; // Dùng để query DB

    @Override
    public RepeatStatus execute(StepContribution contribution, ChunkContext chunkContext) throws Exception {
        System.out.println(">>> [Tasklet] Bắt đầu tạo báo cáo Jasper...");

        // 1. Lấy dữ liệu từ Database (Bảng attendance mà Writer vừa ghi vào)
        // Lưu ý: Dùng Alias (AS) để tên cột khớp với tên biến trong AttendanceDTO
        String sql = "SELECT " +
                "emp_no AS no, " +
                "emp_id AS id, " +
                "full_name AS name, " +
                "email AS email, " +
                "time_in AS timeIn, " +
                "time_out AS timeOut " +
                "FROM attendance";

        // Map kết quả query thẳng vào List<AttendanceDTO>
        List<AttendanceDTO> data = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(AttendanceDTO.class));

        if (data.isEmpty()) {
            System.out.println(">>> [Warning] Không có dữ liệu trong Database để xuất báo cáo!");
            return RepeatStatus.FINISHED;
        }

        System.out.println(">>> Đã load được " + data.size() + " dòng từ Database.");

        // 2. Load file template .jrxml
        // Đảm bảo file .jrxml của bạn nằm trong src/main/resources/
        InputStream reportStream = new ClassPathResource("Blank_A4.jrxml").getInputStream();
        JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);

        // 3. Đổ dữ liệu vào Report
        JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(data);
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("CreatedBy", "Spring Batch System");

        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, dataSource);

        // 4. Tạo thư mục output nếu chưa có
        String outputDir = "D:/do an/BATCH/BAOCAO";
        Files.createDirectories(Paths.get(outputDir));

        // 5. Xuất ra file PDF
        String fileName = "DailyReport_" + System.currentTimeMillis() + ".pdf";
        String outputPath = outputDir + fileName;

        JasperExportManager.exportReportToPdfFile(jasperPrint, outputPath);

        System.out.println(">>> Báo cáo đã xuất thành công tại: " + outputPath);

        return RepeatStatus.FINISHED;
    }
}