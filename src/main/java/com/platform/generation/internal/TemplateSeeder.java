package com.platform.generation.internal;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class TemplateSeeder {

    private final SectionTemplateRepository repository;

    TemplateSeeder(SectionTemplateRepository repository) {
        this.repository = repository;
    }

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void seedInitialTemplates() {
        seed("COVER_PAGE", "CLASS_A", "Cover Page", """
                DRAFT RED HERRING PROSPECTUS
                Dated: {{fact:FILING.draft_date}}
                Please read Section 32 of the Companies Act, 2013
                
                {{fact:ISSUER.company_name}}
                Incorporated under the Companies Act, 1956/2013
                Registered Office: {{fact:ISSUER.registered_office}}
                Corporate Identity Number (CIN): {{fact:ISSUER.cin}}
                Contact Person: {{fact:ISSUER.contact_person}} | Email: {{fact:ISSUER.contact_email}}
                
                THE ISSUE
                Public issue of up to {{fact:FILING.total_issue_shares}} Equity Shares of face value of Rs. {{fact:ISSUER.face_value}} each of {{fact:ISSUER.company_name}} for cash at a price of Rs. {{fact:FILING.issue_price}} per Equity Share aggregating up to Rs. {{fact:FILING.issue_size_inr}}.
                """);

        seed("DEFINITIONS", "CLASS_A", "Definitions and Abbreviations", """
                DEFINITIONS AND ABBREVIATIONS
                Company / Issuer: {{fact:ISSUER.company_name}}, a company incorporated under the laws of India having CIN {{fact:ISSUER.cin}}.
                Promoter(s): {{fact:ISSUER.promoter_names}}
                Lead Manager / Merchant Banker: {{fact:MANDATE.merchant_banker_name}}
                Issue Size: Up to Rs. {{fact:FILING.issue_size_inr}}
                """);

        seed("FORWARD_LOOKING_STATEMENTS", "CLASS_A", "Forward-Looking Statements", """
                FORWARD-LOOKING STATEMENTS
                This Draft Red Herring Prospectus of {{fact:ISSUER.company_name}} contains certain forward-looking statements. These forward-looking statements generally can be identified by words or phrases such as "aim", "anticipate", "believe", "expect", "estimate", "intend", "objective", "plan", "project", "will", "will continue", "will pursue" or other words or phrases of similar import. All statements regarding our Company's expected financial condition and results of operations and business plans and prospects are forward-looking statements.
                """);

        seed("OFFER_PROCEDURE", "CLASS_A", "Offer Procedure and Terms", """
                OFFER PROCEDURE AND TERMS OF THE ISSUE
                The Issue is being made by {{fact:ISSUER.company_name}} in accordance with Chapter IX of the SEBI (Issue of Capital and Disclosure Requirements) Regulations, 2018, as amended ("SEBI ICDR Regulations"), for SME IPOs on {{fact:FILING.exchange_name}}.
                """);

        seed("DECLARATION", "CLASS_A", "Declaration", """
                DECLARATION
                We hereby certify and declare that all relevant provisions of the Companies Act, 2013 and the rules, regulations and guidelines issued by the Government of India, or the regulations or guidelines issued by the Securities and Exchange Board of India, as the case may be, have been complied with and no statement made in this Draft Red Herring Prospectus is contrary to the provisions of the Companies Act, 2013, the Securities Contracts (Regulation) Act, 1956, the Securities and Exchange Board of India Act, 1992 or the rules, regulations or guidelines issued thereunder, as the case may be. We further certify that all the statements in this Draft Red Herring Prospectus are true and correct.
                
                Signed by Directors of {{fact:ISSUER.company_name}}:
                Managing Director: {{fact:DIRECTOR[MD].name}}
                Whole-time Director: {{fact:DIRECTOR[WTD].name}}
                """);

        seed("DISCLAIMERS", "CLASS_A", "SEBI Disclaimer Clause", """
                DISCLAIMER CLAUSE OF SEBI
                IT IS TO BE DISTINCTLY UNDERSTOOD THAT SUBMISSION OF THE DRAFT RED HERRING PROSPECTUS TO THE SECURITIES AND EXCHANGE BOARD OF INDIA (SEBI) SHOULD NOT IN ANY WAY BE DEEMED OR CONSTRUED THAT THE SAME HAS BEEN CLEARED OR APPROVED BY SEBI. SEBI DOES NOT TAKE ANY RESPONSIBILITY EITHER FOR THE FINANCIAL SOUNDNESS OF ANY SCHEME OR THE PROJECT FOR WHICH THE ISSUE IS PROPOSED TO BE MADE OR FOR THE CORRECTNESS OF THE STATEMENTS MADE OR OPINIONS EXPRESSED IN THIS DRAFT RED HERRING PROSPECTUS.
                """);

        seed("CAPITAL_STRUCTURE", "CLASS_B", "Capital Structure",
                "Structured capital history, holding pattern, and share capital schedules generated deterministically from cap table snapshots.");
        seed("DIRECTOR_PARTICULARS", "CLASS_B", "Our Management - Directors and KMPs",
                "Structured presentation of Director profiles, DINs, qualifications, and designations.");
        seed("LITIGATION_TABLES", "CLASS_B", "Outstanding Litigation and Material Developments",
                "Structured summary of active litigation matters involving the Issuer, Promoters, and Directors.");
        seed("RPT_TABLES", "CLASS_B", "Related Party Transactions",
                "Summary of material related party transactions compiled from verified source disclosures.");
        seed("GROUP_COMPANIES", "CLASS_B", "Group Companies",
                "Particulars of identified group companies and promoter interests per SEBI ICDR regulations.");
    }

    private void seed(String code, String clazz, String name, String content) {
        if (repository.findBySectionCode(code).isEmpty()) {
            repository.save(new SectionTemplate(code, clazz, name, content.trim()));
        }
    }
}
