package org.bsl.meetingroom.mail;

import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BilingualMailTest {
    @Test void localizesLegacyLabelsWithoutChangingMeetingData() {
        String html=BookingMailTemplates.part("detailsTitle","<div>Suject</div>")
            +BookingMailTemplates.part("meetingTitleValue","<div>Factory 2</div>")
            +BookingMailTemplates.part("meetingTitleLabel","Subject")
            +BookingMailTemplates.part("locationLabel","<div>Factory</div>")
            +BookingMailTemplates.part("locationValue","<strong>Factory 1</strong>");
        var mail=BilingualMail.render(new BookingMailTemplates.Content("Custom subject",html),
            Set.of("subject","detailsTitle","meetingTitleLabel","locationLabel"));
        assertTrue(mail.html().contains("<div>Subject / Chủ đề</div>"));
        assertTrue(mail.html().contains("Subject / Chủ đề<!--/mail:meetingTitleLabel-->"));
        assertTrue(mail.html().contains("<div>Factory / Nhà máy</div>"));
        assertTrue(mail.html().contains("<strong>Factory 1 / Nhà máy 1</strong>"));
        assertTrue(mail.html().contains("<div>Factory 2</div>"));
        assertEquals("Custom subject",mail.subject());
    }
    @Test void upgradesOldMeetingSubjectLabelsWithoutRenamingMeetingData() {
        String html=BookingMailTemplates.part("detailsTitle","<div>Meeting</div>")
            +BookingMailTemplates.part("meetingTitleLabel","Meeting Title / Tiêu đề cuộc họp")
            +BookingMailTemplates.part("meetingTitleValue","Meeting Title")
            +BookingMailTemplates.part("locationLabel","Meeting Title");
        var result=BilingualMail.render(new BookingMailTemplates.Content("Meeting Title",html),
            Set.of("subject","detailsTitle","meetingTitleLabel","locationLabel"));
        assertTrue(result.html().contains("<div>Subject / Chủ đề</div>"));
        assertTrue(result.html().contains("Subject / Chủ đề<!--/mail:meetingTitleLabel-->"));
        assertTrue(result.html().contains("<!--mail:meetingTitleValue-->Meeting Title<!--/mail:meetingTitleValue-->"));
        assertTrue(result.html().contains("<!--mail:locationLabel-->Meeting Title<!--/mail:locationLabel-->"));
        assertEquals("Meeting Title",result.subject());
        assertEquals("Subject",BilingualMail.normalizeSubjectLabel("meetingTitleLabel","Meeting Title"));
        assertEquals("Subject",BilingualMail.normalizeSubjectLabel("detailsTitle","Meeting"));
        assertEquals("Custom heading",BilingualMail.normalizeSubjectLabel("detailsTitle","Custom heading"));
    }
    @Test void leavesOtherCustomTextAndLocationNamesUnchanged() {
        String html=BookingMailTemplates.part("locationLabel","Venue")
            +BookingMailTemplates.part("locationValue","Factory Research Center")
            +BookingMailTemplates.part("detailsTitle","Custom heading");
        assertEquals(html,BilingualMail.render(new BookingMailTemplates.Content("Test",html),
            Set.of("locationLabel","detailsTitle")).html());
    }
    @Test void doesNotDuplicateTranslationOrTranslateCustomLocationValue() {
        String html=BookingMailTemplates.part("locationLabel","Factory / Nhà máy")
            +BookingMailTemplates.part("locationValue","Factory 1")
            +BookingMailTemplates.part("detailsTitle","Subject / Chủ đề");
        assertEquals(html,BilingualMail.render(new BookingMailTemplates.Content("Test",html),
            Set.of("locationValue")).html());
    }
}
