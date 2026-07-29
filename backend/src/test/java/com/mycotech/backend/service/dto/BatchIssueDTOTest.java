package com.mycotech.backend.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.mycotech.backend.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class BatchIssueDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(BatchIssueDTO.class);
        BatchIssueDTO batchIssueDTO1 = new BatchIssueDTO();
        batchIssueDTO1.setId(1L);
        BatchIssueDTO batchIssueDTO2 = new BatchIssueDTO();
        assertThat(batchIssueDTO1).isNotEqualTo(batchIssueDTO2);
        batchIssueDTO2.setId(batchIssueDTO1.getId());
        assertThat(batchIssueDTO1).isEqualTo(batchIssueDTO2);
        batchIssueDTO2.setId(2L);
        assertThat(batchIssueDTO1).isNotEqualTo(batchIssueDTO2);
        batchIssueDTO1.setId(null);
        assertThat(batchIssueDTO1).isNotEqualTo(batchIssueDTO2);
    }
}
