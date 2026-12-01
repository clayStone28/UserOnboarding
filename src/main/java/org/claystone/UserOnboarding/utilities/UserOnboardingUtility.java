package org.claystone.UserOnboarding.utilities;

public class UserOnboardingUtility {
    public UserOnboardingUtility() {
// =========================================================================
// PAYU ENVIRONMENTS (Section A2)
// =========================================================================
// Test Environment
        String PAYU_TEST_AUTH_BASE_URL    = "https://test-accounts.payu.in";
        String PAYU_TEST_PARTNER_BASE_URL = "https://test-partner.payu.in";

// Production Environment
        String PAYU_PROD_AUTH_BASE_URL    = "https://accounts.payu.in";
        String PAYU_PROD_PARTNER_BASE_URL = "https://partner.payu.in";

// =========================================================================
// PAYU ENDPOINTS (Section A6 & Part B)
// =========================================================================
// Step 00: Authentication -> Call against AUTH_BASE_URL (POST)
        String PAYU_OAUTH_TOKEN_ENDPOINT             = "/oauth/token";

// Steps 01–19: Onboarding & KYC -> Call against PARTNER_BASE_URL
        String PAYU_CREATE_MERCHANT_ENDPOINT         = "/api/v3/merchants";                                              // Step 01 (POST)
        String PAYU_UPDATE_MERCHANT_ENDPOINT         = "/api/v1/merchants/{uuid}/update";                                // Steps 02, 04, 05, 08, 11, 12 (PUT)
        String PAYU_SEND_CKYC_OTP_ENDPOINT           = "/api/v3/merchants/kyc_document/send_ckyc_otp";                   // Step 03A (POST)
        String PAYU_VERIFY_CKYC_OTP_ENDPOINT         = "/api/v3/merchants/kyc_document/verify_ckyc_otp";                 // Step 03B (POST)
        String PAYU_FETCH_CKYC_DATA_ENDPOINT         = "/api/v3/merchants/kyc_document/ckyc_data";                       // Step 03C (POST)
        String PAYU_SUBMIT_CONSENTS_ENDPOINT         = "/api/v1/merchants/{uuid}/submit_consents";                       // Step 03D (POST)
        String PAYU_ADD_BANK_STATEMENT_ENDPOINT      = "/api/v1/merchants/{uuid}/add_bank_verification_proof";           // Step 06 (POST - POS only)
        String PAYU_UPLOAD_KYC_DOC_ENDPOINT          = "/api/v3/merchants/{mid}/kyc_document";                           // Steps 07, 13, 18 (POST)
        String PAYU_SIGNATORY_DETAILS_ENDPOINT       = "/api/v1/merchants/{uuid}/signatory_details";                     // Steps 09, 15 (PUT)
        String PAYU_GENERATE_DIGILOCKER_ENDPOINT     = "/api/v3/merchants/{mid}/kyc_document/generate_digilocker_link";   // Step 10 (POST)
        String PAYU_CREATE_VKYC_ENDPOINT             = "/api/v3/merchants/kyc_document/create_vkyc_profile";             // Step 14 (POST)
        String PAYU_DIGILOCKER_UBO_ENDPOINT          = "/api/v3/merchants/{mid}/kyc_document/generate_digilocker_link_for_ubo"; // Step 15B-i (POST)
        String PAYU_AADHAAR_XML_UBO_ENDPOINT         = "/api/v3/merchants/kyc_document/aadhaar_xml_offline_for_ubo";     // Step 15B-ii (POST)
        String PAYU_SUBMIT_BUSINESS_MEMBERS_ENDPOINT = "/api/v1/merchants/{uuid}/submit_business_members";               // Step 16 (PUT)
        String PAYU_FETCH_REQUIRED_DOCS_ENDPOINT     = "/api/v3/merchants/{mid}/kyc_document/required_docs";             // Step 17 (GET)
        String PAYU_GENERATE_ESIGN_ENDPOINT          = "/api/v1/merchants/{uuid}/generate_merged_document_for_esign";    // Step 19 (GET)
        String PAYU_GET_MERCHANT_ENDPOINT            = "/api/v1/merchants/{merchant_id}";                                // Status Polling (GET)[cite: 1, 3, 4, 8]

    }
}
