package batch.demo4;
import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/jobs")
public class JobController {

    @Autowired
    private JobLauncher jobLauncher;
    @Autowired
    @Qualifier("importUserJob") // tim bean
    private Job importUserJob;

    @Autowired
    private Job job;

    @PostMapping("/import")
    public String importCsvToDb() {
        try {
            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("id", System.currentTimeMillis())
                    .toJobParameters();

            jobLauncher.run(job, jobParameters);
            return "Job thanh cong";
        } catch (Exception e) {
            e.printStackTrace();
            return "job loi roi hmu hmu" + e.getMessage();
        }
    }
    //<giay phut gio ngay

//    @Scheduled(cron = "59 15 15 * * ?")
@Scheduled(fixedRate = 50000)
    public void runScheduledJob() {
        try {

            JobParameters jobParameters = new JobParametersBuilder()
                    .addLong("schedulerRunId", System.currentTimeMillis())
                    .toJobParameters();

            System.out.println("\n\n\nBat dau chay 1 Job, thoi gian hien tai: "+ System.currentTimeMillis()+"\n\n");


            jobLauncher.run(importUserJob, jobParameters);

        } catch (Exception e) {
            System.err.println("Scheduled job failed: " + e.getMessage());
        }
    }
}