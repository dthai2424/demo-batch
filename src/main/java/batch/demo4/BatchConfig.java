package batch.demo4;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JdbcBatchItemWriter;
import org.springframework.batch.item.database.builder.JdbcBatchItemWriterBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

@Configuration
public class BatchConfig {

    // ... (Giữ nguyên phần Reader và Writer ở trên) ...
    @Bean
    public FlatFileItemReader<AttendanceDTO> reader() {
        return new FlatFileItemReaderBuilder<AttendanceDTO>()
                .name("attendanceReader")
                .resource(new ClassPathResource("cham_cong.csv"))
                .delimited()
                .names("no", "id", "name", "email", "timeIn", "timeOut")
                .linesToSkip(1)
                .targetType(AttendanceDTO.class)
                .build();
    }

    @Bean
    public JdbcBatchItemWriter<AttendanceDTO> writer(DataSource dataSource) {
        return new JdbcBatchItemWriterBuilder<AttendanceDTO>()
                .itemSqlParameterSourceProvider(new org.springframework.batch.item.database.BeanPropertyItemSqlParameterSourceProvider<>())
                .sql("INSERT INTO attendance (emp_no, emp_id, full_name, email, time_in, time_out) VALUES (:no, :id, :name, :email, :timeIn, :timeOut)")
                .dataSource(dataSource)
                .build();
    }

    // --- CÁC PHẦN CẦN SỬA Ở DƯỚI ---

    // 1. Step Import (CSV -> DB)
    @Bean
    public Step step1(JobRepository jobRepository,
                      PlatformTransactionManager transactionManager,
                      FlatFileItemReader<AttendanceDTO> reader,
                      AttendanceProcessor processor,
                      JdbcBatchItemWriter<AttendanceDTO> writer) {
        return new StepBuilder("step1", jobRepository)
                .<AttendanceDTO, AttendanceDTO>chunk(10, transactionManager)
                .reader(reader)
                .processor(processor)
                .writer(writer)
                .build();
    }

    // 2. Step Report (Gọi Tasklet) - QUAN TRỌNG: Phải có @Bean
    @Bean
    public Step reportStep(JobRepository jobRepository,
                           PlatformTransactionManager transactionManager,
                           ReportTasklet reportTasklet) { // Inject Tasklet vào đây
        return new StepBuilder("reportStep", jobRepository)
                .tasklet(reportTasklet, transactionManager)
                .build();
    }

    // 3. Job (Nối 2 step lại với nhau)
    @Bean
    public Job importUserJob(JobRepository jobRepository,
                             Step step1,
                             Step reportStep) { // Inject cả 2 step vào
        return new JobBuilder("importUserJob", jobRepository)
                .start(step1)       // Chạy import trước
                .next(reportStep)   // Import xong thì chạy report
                .build();
    }
}