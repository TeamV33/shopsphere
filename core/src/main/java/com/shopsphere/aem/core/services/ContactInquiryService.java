package com.shopsphere.aem.core.services;

/**
 * Persists customer contact inquiries in JCR and initiates AEM review workflows.
 */
public interface ContactInquiryService {

    InquiryResult submitInquiry(String name, String email, String subject, String orderNumber, String message);

    /**
     * Outcome returned after storing a contact inquiry and attempting workflow launch.
     */
    class InquiryResult {
        private final boolean success;
        private final String inquiryId;
        private final boolean workflowStarted;
        private final String message;

        public InquiryResult(final boolean success, final String inquiryId,
                final boolean workflowStarted, final String message) {
            this.success = success;
            this.inquiryId = inquiryId;
            this.workflowStarted = workflowStarted;
            this.message = message;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getInquiryId() {
            return inquiryId;
        }

        public boolean isWorkflowStarted() {
            return workflowStarted;
        }

        public String getMessage() {
            return message;
        }
    }
}
