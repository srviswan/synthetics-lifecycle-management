import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.synthetics.equityswap.tradecapture.model.EnrichmentRuleDefinition;
import java.time.LocalDateTime;

@SpringBootApplication
public class UpdateRuleStatus {
    
    public static void main(String[] args) {
        SpringApplication.run(UpdateRuleStatus.class, args);
    }
    
    @Component
    public static class RuleStatusUpdater implements CommandLineRunner {
        
        @Autowired
        private com.synthetics.equityswap.tradecapture.service.EnrichmentRuleManagementService ruleService;
        
        @Override
        public void run(String... args) throws Exception {
            System.out.println("Updating rule status...");
            
            try {
                // Get the existing rule
                EnrichmentRuleDefinition rule = ruleService.getRule("DEBUG-TEST-001");
                System.out.println("Found rule: " + rule.getRuleId() + " with status: " + rule.getStatus());
                
                // Update the status to ACTIVE
                rule.setStatus("ACTIVE");
                rule.setEnabled(true);
                rule.setUpdatedBy("system");
                rule.setUpdatedAt(LocalDateTime.now());
                
                // Update the rule
                EnrichmentRuleDefinition updatedRule = ruleService.updateRule("DEBUG-TEST-001", rule, "system");
                
                System.out.println("Successfully updated rule status to: " + updatedRule.getStatus());
                System.out.println("Rule enabled: " + updatedRule.getEnabled());
                
                // Exit after successful update
                System.exit(0);
                
            } catch (Exception e) {
                System.err.println("Error updating rule status: " + e.getMessage());
                e.printStackTrace();
                System.exit(1);
            }
        }
    }
} 