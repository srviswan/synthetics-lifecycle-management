import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.synthetics.equityswap.tradecapture.model.EnrichmentRuleDefinition;
import com.synthetics.equityswap.tradecapture.enrichment.EnrichmentCategory;
import java.time.LocalDateTime;

@SpringBootApplication
public class TestRuleInserter {
    
    public static void main(String[] args) {
        SpringApplication.run(TestRuleInserter.class, args);
    }
    
    @Component
    public static class RuleInserter implements CommandLineRunner {
        
        @Autowired
        private com.synthetics.equityswap.tradecapture.service.EnrichmentRuleManagementService ruleService;
        
        @Override
        public void run(String... args) throws Exception {
            System.out.println("Starting rule insertion test...");
            
            try {
                // Create a simple test rule
                EnrichmentRuleDefinition rule = new EnrichmentRuleDefinition();
                rule.setRuleId("DEBUG-TEST-001");
                rule.setRuleName("Debug Test Rule");
                rule.setCategory(EnrichmentCategory.SPREAD);
                rule.setPriority(1);
                rule.setDescription("Simple test rule for debugging Groovy engine");
                rule.setVersion("1.0");
                rule.setEnabled(true);
                rule.setRuleType("SPREAD_CALCULATION");
                rule.setRuleEngine("GROOVY");
                rule.setRuleScript("""
                    // Simple test script
                    def spread = 0.001
                    log.info("Executing debug test rule for client: {}", rawTrade.client)
                    
                    if (rawTrade.client == "XYZ") {
                        spread = 0.003
                        log.info("Applied XYZ spread: {}", spread)
                    } else if (rawTrade.client == "ABC") {
                        spread = 0.002
                        log.info("Applied ABC spread: {}", spread)
                    }
                    
                    // Update the blotter
                    currentBlotter.spread = new BigDecimal(spread)
                    
                    // Return result
                    return [
                        spread: spread,
                        appliedRule: "DEBUG-TEST-001",
                        client: rawTrade.client,
                        success: true
                    ]
                    """);
                rule.setRuleConfig("{\"defaultSpread\": 0.001}");
                rule.setConditions("{\"client\": [\"XYZ\", \"ABC\"]}");
                rule.setParameters("{\"spreadMultiplier\": 1.0}");
                rule.setIsEconomic(true);
                rule.setEconomicImpact("Test rule for debugging");
                rule.setRiskLevel("LOW");
                rule.setApprovalRequired(false);
                rule.setApprovalLevel("TRADER");
                rule.setAllowedUserGroups("TRADING_DESK");
                rule.setRestrictedUserGroups("COMPLIANCE");
                rule.setStatus("ACTIVE");
                rule.setEffectiveFrom(LocalDateTime.now());
                rule.setTags("debug,test,groovy");
                rule.setMetadata("{\"test\": true, \"debug\": true}");
                
                // Insert the rule
                EnrichmentRuleDefinition savedRule = ruleService.createRule(rule, "system");
                
                System.out.println("Successfully inserted test rule!");
                System.out.println("Rule ID: " + savedRule.getRuleId());
                System.out.println("Rule Name: " + savedRule.getRuleName());
                System.out.println("Status: " + savedRule.getStatus());
                
                // Exit after successful insertion
                System.exit(0);
                
            } catch (Exception e) {
                System.err.println("Error inserting rule: " + e.getMessage());
                e.printStackTrace();
                System.exit(1);
            }
        }
    }
} 