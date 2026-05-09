package com.banking.savings_account_service.integration;

import com.banking.savings_account_service.dto.AccountCreateRequest;
import com.banking.savings_account_service.dto.DepositRequest;
import com.banking.savings_account_service.dto.TransferRequest;
import com.banking.savings_account_service.dto.UserCreateRequest;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
@AutoConfigureMockMvc
@Testcontainers
public class BankingFlowIntegrationTest {

        @Container
        static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine");

        @DynamicPropertySource
        static void configureProperties(DynamicPropertyRegistry registry) {
                registry.add("spring.datasource.url", postgres::getJdbcUrl);
                registry.add("spring.datasource.username", postgres::getUsername);
                registry.add("spring.datasource.password", postgres::getPassword);
                registry.add("spring.datasource.driver-class-name", () -> "org.postgresql.Driver");

                registry.add("spring.flyway.enabled", () -> false);
                
                // Manually run Flyway to ensure it executes against Testcontainers
                org.flywaydb.core.Flyway.configure()
                        .dataSource(postgres.getJdbcUrl(), postgres.getUsername(), postgres.getPassword())
                        .locations("classpath:db/migration")
                        .load()
                        .migrate();

                registry.add("spring.jpa.properties.hibernate.dialect", () -> "org.hibernate.dialect.PostgreSQLDialect");

                registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
                registry.add("spring.sql.init.mode", () -> "never");
        }

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private ObjectMapper objectMapper;

        @Test
        void testFullBankingFlow() throws Exception {
                // 1. Create User 1
                UserCreateRequest user1Req = new UserCreateRequest();
                user1Req.setName("Alice");
                user1Req.setEmail("alice@example.com");

                mockMvc.perform(post("/api/v1/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(user1Req)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(1));

                // 2. Create User 2
                UserCreateRequest user2Req = new UserCreateRequest();
                user2Req.setName("Bob");
                user2Req.setEmail("bob@example.com");

                mockMvc.perform(post("/api/v1/users")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(user2Req)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(2));

                // 3. Create Account 1 with Initial Balance
                AccountCreateRequest acc1Req = new AccountCreateRequest();
                acc1Req.setUserId(1L);
                acc1Req.setHolderName("Alice");
                acc1Req.setInitialBalance(new BigDecimal("1000.00"));

                mockMvc.perform(post("/api/v1/accounts")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(acc1Req)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(1))
                                .andExpect(jsonPath("$.balance").value(1000.00));

                // 4. Create Account 2
                AccountCreateRequest acc2Req = new AccountCreateRequest();
                acc2Req.setUserId(2L);
                acc2Req.setHolderName("Bob");
                acc2Req.setInitialBalance(new BigDecimal("0.00"));

                mockMvc.perform(post("/api/v1/accounts")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(acc2Req)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(2))
                                .andExpect(jsonPath("$.balance").value(0.00));

                // 5. Deposit to Account 1
                DepositRequest depositReq = new DepositRequest();
                depositReq.setAmount(new BigDecimal("500.00"));
                depositReq.setDescription("Bonus");

                mockMvc.perform(post("/api/v1/accounts/1/deposit")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(depositReq)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.balance").value(1500.00));

                // 6. Withdraw from Account 1
                DepositRequest withdrawReq = new DepositRequest();
                withdrawReq.setAmount(new BigDecimal("200.00"));
                withdrawReq.setDescription("ATM");

                mockMvc.perform(post("/api/v1/accounts/1/withdraw")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(withdrawReq)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.balance").value(1300.00));

                // 7. Transfer from Account 1 to Account 2
                TransferRequest transferReq = new TransferRequest();
                transferReq.setFromAccountId(1L);
                transferReq.setToAccountId(2L);
                transferReq.setAmount(new BigDecimal("300.00"));
                transferReq.setDescription("Rent");

                mockMvc.perform(post("/api/v1/transfers")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(transferReq)))
                                .andExpect(status().isOk());

                // Verify balances after transfer
                mockMvc.perform(get("/api/v1/accounts/1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.balance").value(1000.00));

                mockMvc.perform(get("/api/v1/accounts/2"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.balance").value(300.00));

                // 8. Get Transaction History for Account 1
                mockMvc.perform(get("/api/v1/accounts/1/transactions"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(4)); // Initial 1000, Deposit 500, Withdraw 200,
                                                                             // Transfer_Out 300

                // 9. Withdraw insufficient balance returns 400
                DepositRequest badWithdrawReq = new DepositRequest();
                badWithdrawReq.setAmount(new BigDecimal("5000.00"));
                badWithdrawReq.setDescription("Too much");

                mockMvc.perform(post("/api/v1/accounts/1/withdraw")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(badWithdrawReq)))
                                .andExpect(status().isBadRequest());

                // 10. Missing account returns 404
                mockMvc.perform(get("/api/v1/accounts/999"))
                                .andExpect(status().isNotFound());
        }
}
