package com.harbor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.harbor.document.DocumentService;
import com.harbor.policy.PolicyRepository;
import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import javax.sql.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doThrow;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:workflow;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class PolicyWorkflowTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate jdbc;
    @Autowired DataSource dataSource;
    @Autowired PolicyRepository policies;
    @Autowired PlatformTransactionManager transactions;
    @MockitoSpyBean DocumentService documents;

    @BeforeEach
    void restoreFixtures() {
        for (String table : new String[]{"audit_records", "document_jobs", "endorsements",
                "policy_history", "coverages", "policies"}) {
            jdbc.update("DELETE FROM " + table);
        }
        new ResourceDatabasePopulator(new ClassPathResource("db/migration/V2__seed_training_data.sql"))
                .execute(dataSource);
    }

    @Test
    void requiresAuthenticationAndScopesPoliciesToAgency() throws Exception {
        mvc.perform(get("/api/policies")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/policies").with(httpBasic("agent", "wrong")))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/api/policies").with(httpBasic("agent", "training123")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mvc.perform(get("/api/policies/CPP-20841").with(httpBasic("agent", "training123")))
                .andExpect(status().isForbidden());
    }

    @Test
    void rejectsInvalidDatesLimitsAndExpiredPoliciesWithoutWrites() throws Exception {
        for (String date : new String[]{"2026-12-09", "2027-07-01", "2026-02-30"}) {
            mvc.perform(post("/api/policies/BOP-10284/endorsements")
                            .with(httpBasic("underwriter", "training123"))
                            .contentType("application/json").content(request(date, "200000", 1)))
                    .andExpect(status().isBadRequest());
        }
        for (String amount : new String[]{"9999", "2000001", "150000", "200000.001"}) {
            mvc.perform(post("/api/policies/BOP-10284/endorsements")
                            .with(httpBasic("underwriter", "training123"))
                            .contentType("application/json").content(request("2026-12-10", amount, 1)))
                    .andExpect(status().isBadRequest());
        }
        mvc.perform(post("/api/policies/CPP-20790/endorsements")
                        .with(httpBasic("underwriter", "training123"))
                        .contentType("application/json").content(request("2026-12-10", "200000", 2)))
                .andExpect(status().isBadRequest());
        assertThat(count("endorsements")).isZero();
    }

    @Test
    void issuesWithHistoryAuditAndDocumentInDatabase() throws Exception {
        String id = createDraft();
        assertThat(limit()).isEqualByComparingTo("150000");
        mvc.perform(post("/api/endorsements/" + id + "/rate").with(httpBasic("agent", "training123")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.annualDelta").value(500))
                .andExpect(jsonPath("$.termDelta").value(278.08));
        mvc.perform(post("/api/endorsements/" + id + "/issue").with(httpBasic("underwriter", "training123")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("Issued"));
        assertThat(limit()).isEqualByComparingTo("200000");
        assertThat(count("policy_history")).isEqualTo(1);
        assertThat(count("document_jobs")).isEqualTo(2);
        mvc.perform(get("/api/policies/BOP-10284/history").with(httpBasic("underwriter", "training123")))
                .andExpect(jsonPath("$[0].coverages[0].limit").value(150000));
        mvc.perform(post("/api/endorsements/" + id + "/issue").with(httpBasic("underwriter", "training123")))
                .andExpect(status().isConflict());
        assertThat(count("document_jobs")).isEqualTo(2);
    }

    @Test
    void preventsDuplicateOpenDraftAndInvalidStateTransitions() throws Exception {
        String id = createDraft();
        mvc.perform(post("/api/policies/BOP-10284/endorsements")
                        .with(httpBasic("underwriter", "training123"))
                        .contentType("application/json").content(request("2026-12-10", "250000", 1)))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/endorsements/" + id + "/issue").with(httpBasic("underwriter", "training123")))
                .andExpect(status().isConflict());
        assertThat(count("endorsements")).isEqualTo(1);
    }

    @Test
    void agentCannotIssueOrProcessDocuments() throws Exception {
        String id = ratedDraft();
        mvc.perform(post("/api/endorsements/" + id + "/issue").with(httpBasic("agent", "training123")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/documents/DOC-1001/process").with(httpBasic("agent", "training123"))
                        .contentType("application/json").content("{\"simulateFailure\":false}"))
                .andExpect(status().isForbidden());
        assertThat(limit()).isEqualByComparingTo("150000");
    }

    @Test
    void rejectsStalePolicyVersionWithoutPartialIssue() throws Exception {
        String id = ratedDraft();
        mvc.perform(post("/api/policies/BOP-10284/training/competing-update")
                        .with(httpBasic("underwriter", "training123"))).andExpect(status().isOk());
        mvc.perform(post("/api/endorsements/" + id + "/issue").with(httpBasic("underwriter", "training123")))
                .andExpect(status().isConflict());
        assertThat(limit()).isEqualByComparingTo("150000");
        assertThat(count("policy_history")).isEqualTo(1);
        assertThat(count("document_jobs")).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT status FROM endorsements WHERE id = ?", String.class, id))
                .isEqualTo("Rated");
    }

    @Test
    void rollsBackEveryIssuanceWriteWhenDocumentQueueFails() throws Exception {
        String id = ratedDraft();
        long auditBefore = count("audit_records");
        doThrow(new IllegalStateException("Injected queue failure")).when(documents)
                .queue(any(), anyString(), anyString());
        assertThatThrownBy(() -> mvc.perform(post("/api/endorsements/" + id + "/issue")
                .with(httpBasic("underwriter", "training123")))).hasRootCauseMessage("Injected queue failure");
        assertThat(limit()).isEqualByComparingTo("150000");
        assertThat(count("policy_history")).isZero();
        assertThat(count("document_jobs")).isEqualTo(1);
        assertThat(count("audit_records")).isEqualTo(auditBefore);
        assertThat(policies.findById("BOP-10284").orElseThrow().getBusinessVersion()).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT status FROM endorsements WHERE id = ?", String.class, id))
                .isEqualTo("Rated");
    }

    @Test
    void retriesDocumentAndIgnoresReplay() throws Exception {
        mvc.perform(get("/api/documents/DOC-1001/content").with(httpBasic("underwriter", "training123")))
                .andExpect(status().isConflict());
        for (int attempt = 0; attempt < 2; attempt++) {
            mvc.perform(post("/api/documents/DOC-1001/process").with(httpBasic("underwriter", "training123"))
                            .contentType("application/json").content("{\"simulateFailure\":false}"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("Ready"))
                    .andExpect(jsonPath("$.attempts").value(4));
        }
        assertThat(count("document_jobs")).isEqualTo(1);
        mvc.perform(get("/api/documents/DOC-1001/content").with(httpBasic("underwriter", "training123")))
                .andExpect(status().isOk());
    }

    @Test
    void aggregatesRepeatedCoverageWithSeparateTypes() throws Exception {
        String body = mvc.perform(get("/api/policies/BOP-10284").with(httpBasic("underwriter", "training123")))
                .andReturn().getResponse().getContentAsString();
        JsonNode totals = mapper.readTree(body).get("totals");
        assertThat(totals.size()).isEqualTo(3);
        assertThat(totals.get(1).get("limit").decimalValue()).isEqualByComparingTo("25000");
        assertThat(totals.get(2).get("limit").decimalValue()).isEqualByComparingTo("5000");
    }

    @Test
    void databaseRejectsARealConcurrentPolicyWrite() throws Exception {
        var bothLoaded = new CountDownLatch(2);
        var allowWrites = new CountDownLatch(1);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var task = (java.util.concurrent.Callable<Boolean>) () -> {
                try {
                    new TransactionTemplate(transactions).executeWithoutResult(transaction -> {
                        var policy = policies.findById("BOP-10284").orElseThrow();
                        bothLoaded.countDown();
                        try {
                            if (!allowWrites.await(5, TimeUnit.SECONDS)) throw new IllegalStateException("Test timed out");
                        } catch (InterruptedException error) {
                            Thread.currentThread().interrupt();
                            throw new IllegalStateException(error);
                        }
                        policy.setBusinessVersion(policy.getBusinessVersion() + 1);
                        policies.saveAndFlush(policy);
                    });
                    return true;
                } catch (org.springframework.orm.ObjectOptimisticLockingFailureException expected) {
                    return false;
                }
            };
            var first = executor.submit(task);
            var second = executor.submit(task);
            assertThat(bothLoaded.await(5, TimeUnit.SECONDS)).isTrue();
            allowWrites.countDown();
            assertThat(first.get(10, TimeUnit.SECONDS)).isNotEqualTo(second.get(10, TimeUnit.SECONDS));
            assertThat(policies.findById("BOP-10284").orElseThrow().getBusinessVersion()).isEqualTo(2);
        }
    }

    private String createDraft() throws Exception {
        String body = mvc.perform(post("/api/policies/BOP-10284/endorsements")
                        .with(httpBasic("underwriter", "training123"))
                        .contentType("application/json").content(request("2026-12-10", "200000", 1)))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        return mapper.readTree(body).get("id").asText();
    }

    private String ratedDraft() throws Exception {
        String id = createDraft();
        mvc.perform(post("/api/endorsements/" + id + "/rate").with(httpBasic("underwriter", "training123")))
                .andExpect(status().isOk());
        return id;
    }

    private String request(String date, String amount, int version) {
        return """
                {"effectiveDate":"%s","newLimit":%s,"basePolicyVersion":%d}
                """.formatted(date, amount, version);
    }

    private BigDecimal limit() {
        return jdbc.queryForObject("SELECT coverage_limit FROM coverages WHERE id = 'COV-101'", BigDecimal.class);
    }

    private long count(String table) {
        return jdbc.queryForObject("SELECT COUNT(*) FROM " + table, Long.class);
    }
}
