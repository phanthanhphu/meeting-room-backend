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
    @Test void localizesSavedDateAndTimeLabelsDespiteCustomFlag() {
        String html=BookingMailTemplates.part("dateLabel","<div>Date</div>")
            +BookingMailTemplates.part("timeLabel","<div>Time</div>")
            +BookingMailTemplates.part("dateValue","06/11/2026")
            +BookingMailTemplates.part("timeValue","09:00 - 10:30");
        var result=BilingualMail.render(new BookingMailTemplates.Content("Test",html),Set.of("dateLabel","timeLabel"));
        assertTrue(result.html().contains("<div>Date / Ngày</div>"));
        assertTrue(result.html().contains("<div>Time / Giờ</div>"));
        assertTrue(result.html().contains("<!--mail:dateValue-->06/11/2026<!--/mail:dateValue-->"));
        assertTrue(result.html().contains("<!--mail:timeValue-->09:00 - 10:30<!--/mail:timeValue-->"));
        assertEquals(result.html(),BilingualMail.render(result,Set.of("dateLabel","timeLabel")).html());
    }
    @Test void normalizesLegacyCapitalizationAndPreservesCustomDateTimeLabels() {
        String html=BookingMailTemplates.part("dateLabel","<div>DATE</div>")
            +BookingMailTemplates.part("timeLabel","<div>TIME</div>");
        var result=BilingualMail.render(new BookingMailTemplates.Content("Test",html),Set.of("dateLabel","timeLabel"));
        assertTrue(result.html().contains("<div>Date / Ngày</div>"));
        assertTrue(result.html().contains("<div>Time / Giờ</div>"));
        String oldBilingual=BookingMailTemplates.part("dateLabel","<div>DATE / NGÀY</div>")
            +BookingMailTemplates.part("timeLabel","<div>TIME / GIỜ</div>");
        var normalized=BilingualMail.render(new BookingMailTemplates.Content("Test",oldBilingual),Set.of("dateLabel","timeLabel"));
        assertEquals(result.html(),normalized.html());
        assertEquals(normalized.html(),BilingualMail.render(normalized,Set.of()).html());
        String custom=BookingMailTemplates.part("dateLabel","Meeting date")
            +BookingMailTemplates.part("timeLabel","Start time");
        assertEquals(custom,BilingualMail.render(new BookingMailTemplates.Content("Test",custom),Set.of("dateLabel","timeLabel")).html());
    }
}
