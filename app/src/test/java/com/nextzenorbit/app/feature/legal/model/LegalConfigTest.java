package com.nextzenorbit.app.feature.legal.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.List;

public class LegalConfigTest {

    @Test
    public void getPolicies_containsAllFourPoliciesInExpectedOrder() {
        List<PolicyItem> policies = LegalConfig.getPolicies();
        assertEquals(4, policies.size());
        assertEquals(PolicyType.TERMS_OF_SERVICE, policies.get(0).getType());
        assertEquals(PolicyType.PRIVACY_POLICY, policies.get(1).getType());
        assertEquals(PolicyType.REFUND_POLICY, policies.get(2).getType());
        assertEquals(PolicyType.COMPLIANCE, policies.get(3).getType());

        for (PolicyItem item : policies) {
            assertNotEquals(0, item.getIconRes());
            assertNotEquals(0, item.getTitleRes());
            assertNotEquals(0, item.getDetailTitleRes());
            assertNotEquals(0, item.getDescriptionRes());
            assertNotEquals(0, item.getLastUpdatedRes());
            assertNotNull(LegalConfig.findPolicy(item.getType()));
        }
    }

    @Test
    public void getDocument_containsExpectedSectionsCardsAndContacts() {
        PolicyDocument terms = LegalPolicyDocuments.getDocument(PolicyType.TERMS_OF_SERVICE);
        assertEquals(0, terms.getFeatureCards().size());
        assertEquals(2, countBlocks(terms, PolicyContentBlock.BlockType.HIGHLIGHT_CARD));
        assertNotNull(terms.getContactInfo());
        assertTrue(terms.getBlocks().size() >= 18);

        PolicyDocument privacy = LegalPolicyDocuments.getDocument(PolicyType.PRIVACY_POLICY);
        assertEquals(3, privacy.getFeatureCards().size());
        assertEquals(0, countBlocks(privacy, PolicyContentBlock.BlockType.HIGHLIGHT_CARD));
        assertNotNull(privacy.getContactInfo());
        assertTrue(privacy.getBlocks().size() >= 20);

        PolicyDocument refund = LegalPolicyDocuments.getDocument(PolicyType.REFUND_POLICY);
        assertEquals(0, refund.getFeatureCards().size());
        assertEquals(1, countBlocks(refund, PolicyContentBlock.BlockType.HIGHLIGHT_CARD));
        assertNotNull(refund.getContactInfo());
        assertEquals(8, refund.getBlocks().size());

        PolicyDocument compliance = LegalPolicyDocuments.getDocument(PolicyType.COMPLIANCE);
        assertEquals(0, compliance.getFeatureCards().size());
        assertEquals(1, countBlocks(compliance, PolicyContentBlock.BlockType.HIGHLIGHT_CARD));
        assertNotNull(compliance.getContactInfo());
        assertEquals(7, compliance.getBlocks().size());
    }

    private static int countBlocks(PolicyDocument document, PolicyContentBlock.BlockType type) {
        int count = 0;
        for (PolicyContentBlock block : document.getBlocks()) {
            if (block.getType() == type) {
                count++;
            }
        }
        return count;
    }
}
