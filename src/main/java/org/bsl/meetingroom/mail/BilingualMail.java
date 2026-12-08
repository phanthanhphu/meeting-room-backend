package org.bsl.meetingroom.mail;

import java.util.*;
import java.util.regex.*;
import org.springframework.web.util.HtmlUtils;

/** Bilingual system text only. Custom fields, meeting data and URLs remain unchanged. */
final class BilingualMail {
    private BilingualMail() {}
    private static final Map<String,String> TEXT = Map.ofEntries(
        Map.entry("Meeting Room Booking","Hệ thống đặt phòng họp"),
        Map.entry("AUTOMATED NOTIFICATION","THÔNG BÁO TỰ ĐỘNG"),
        Map.entry("New booking request","Yêu cầu đặt phòng mới"),
        Map.entry("Booking request received","Đã nhận yêu cầu đặt phòng"),
        Map.entry("Booking cancellation","Hủy lịch đặt phòng"),
        Map.entry("Booking request expired","Yêu cầu đặt phòng hết hạn"),
        Map.entry("Auto-cancelled booking request","Yêu cầu đặt phòng tự động bị hủy"),
        Map.entry("Booking admin notification","Thông báo quản trị đặt phòng"),
        Map.entry("Booking confirmation","Xác nhận đặt phòng"),
        Map.entry("Booking status","Trạng thái đặt phòng"),
        Map.entry("Email configuration","Cấu hình email"),
        Map.entry("PENDING APPROVAL","CHỜ PHÊ DUYỆT"),
        Map.entry("APPROVED","ĐÃ DUYỆT"),
        Map.entry("REJECTED","ĐÃ TỪ CHỐI"),
        Map.entry("CANCELLED","ĐÃ HỦY"),
        Map.entry("TEST MESSAGE","EMAIL THỬ NGHIỆM"),
        Map.entry("Dear Room Manager,","Kính gửi Quản lý phòng họp,"),
        Map.entry("A new meeting room request is awaiting your review.","Có yêu cầu đặt phòng mới đang chờ bạn xem xét."),
        Map.entry("Please sign in to review and decide on this request.","Vui lòng đăng nhập để xem xét và xử lý yêu cầu."),
        Map.entry("Your request has been received and is waiting for approval.","Yêu cầu của bạn đã được tiếp nhận và đang chờ duyệt."),
        Map.entry("You will receive a separate email when the room manager approves or rejects it.","Bạn sẽ nhận email riêng khi quản lý phòng duyệt hoặc từ chối yêu cầu."),
        Map.entry("The following meeting room booking has been cancelled.","Lịch đặt phòng dưới đây đã bị hủy."),
        Map.entry("If the meeting had been approved, the Outlook invitation has been cancelled as well.","Nếu cuộc họp đã được duyệt, lời mời Outlook cũng đã được hủy."),
        Map.entry("Your booking request was automatically cancelled because the meeting date passed before it was approved.","Yêu cầu đặt phòng tự động bị hủy vì đã qua ngày họp mà chưa được duyệt."),
        Map.entry("Please create a new booking request for a future date if needed.","Vui lòng tạo yêu cầu đặt phòng mới cho ngày trong tương lai nếu cần."),
        Map.entry("A pending booking was automatically cancelled because its meeting date passed without approval.","Một yêu cầu đang chờ đã tự động bị hủy vì quá ngày họp mà chưa được duyệt."),
        Map.entry("No action is required. This request is no longer awaiting approval.","Không cần thao tác. Yêu cầu này không còn chờ duyệt."),
        Map.entry("A booking has been approved and the requester has been notified separately.","Lịch đặt đã được duyệt và người yêu cầu đã được thông báo riêng."),
        Map.entry("This is an informational management notice; it does not reserve your personal Outlook calendar.","Đây là thông báo quản trị; không đặt lịch Outlook cá nhân của bạn."),
        Map.entry("A booking request has been rejected and the requester has been notified.","Yêu cầu đã bị từ chối và người đặt đã được thông báo."),
        Map.entry("This message is for administrative tracking.","Email này dùng để theo dõi quản trị."),
        Map.entry("A meeting room reservation has been cancelled and is no longer active.","Lịch đặt phòng đã bị hủy và không còn hiệu lực."),
        Map.entry("If the booking had been approved, a separate Outlook cancellation was sent to its owner.","Nếu lịch đã được duyệt, thông báo hủy Outlook riêng đã được gửi cho người đặt."),
        Map.entry("Your meeting room booking request has been approved.","Yêu cầu đặt phòng của bạn đã được duyệt."),
        Map.entry("Select Accept in the Outlook invitation to add this meeting to your calendar.","Chọn Accept trong lời mời Outlook để thêm cuộc họp vào lịch của bạn."),
        Map.entry("Your meeting room booking request has been rejected.","Yêu cầu đặt phòng của bạn đã bị từ chối."),
        Map.entry("Please choose another available time slot or meeting room.","Vui lòng chọn khung giờ hoặc phòng họp khác còn trống."),
        Map.entry("This test email confirms that the configured SMTP sender has been accepted by the mail service.","Email thử nghiệm xác nhận dịch vụ thư đã chấp nhận người gửi SMTP được cấu hình."),
        Map.entry("No booking was created or changed.","Không có lịch đặt nào được tạo hoặc thay đổi."),
        Map.entry("Meeting","Cuộc họp"),
        Map.entry("Subject","Chủ đề"),
        Map.entry("Date","Ngày"),
        Map.entry("Time","Giờ"),
        Map.entry("Meeting Room","Phòng họp"),
        Map.entry("Location","Địa điểm"),
        Map.entry("Requested By","Người yêu cầu"),
        Map.entry("Purpose","Mục đích"),
        Map.entry("Attendees","Người tham dự"),
        Map.entry("Processed By","Người xử lý"),
        Map.entry("Reason for rejection","Lý do từ chối"),
        Map.entry("Rejection reason","Lý do từ chối"),
        Map.entry("Review Booking","Duyệt yêu cầu"),
        Map.entry("View My Booking","Xem lịch của tôi"),
        Map.entry("View My Bookings","Xem lịch của tôi"),
        Map.entry("View Booking Details","Xem chi tiết"),
        Map.entry("View Booking","Xem lịch đặt"),
        Map.entry("This is an automated message from Meeting Room Booking. Please do not reply to this email.","Đây là email tự động từ hệ thống đặt phòng họp. Vui lòng không trả lời.")
    );
    private static final Map<String,String> SUBJECTS = Map.ofEntries(
        Map.entry("[Meeting Room] New booking request - ","Yêu cầu đặt phòng mới"),
        Map.entry("[Meeting Room] Request received - ","Đã nhận yêu cầu"),
        Map.entry("[Meeting Room] Booking cancelled - ","Đã hủy lịch"),
        Map.entry("[Meeting Room] Unapproved request expired - ","Yêu cầu hết hạn"),
        Map.entry("[Meeting Room Admin] Unapproved request expired - ","Yêu cầu hết hạn"),
        Map.entry("[Meeting Room Admin] Approved booking - ","Đã duyệt lịch"),
        Map.entry("[Meeting Room Admin] Rejected booking - ","Đã từ chối lịch"),
        Map.entry("[Meeting Room Admin] Cancelled booking - ","Đã hủy lịch"),
        Map.entry("[Meeting Room] Booking approved - ","Đã duyệt lịch"),
        Map.entry("[Meeting Room] Booking rejected - ","Đã từ chối lịch"));
    private static final List<String> PARTS = List.of("brandTitle","brandSubtitle","heading","statusLabel","greeting","intro","outro","detailsTitle","meetingTitleLabel","dateLabel","timeLabel","roomLabel","locationLabel","locationValue","requestedByLabel","purposeLabel","attendeesLabel","processedByLabel","rejectionReasonLabel","footer","button");
    /** Upgrade only the old standard meeting-subject labels; keep custom labels and data. */
    static String normalizeSubjectLabel(String part, String value) {
        if (part.equals("meetingTitleLabel") || part.equals("detailsTitle")) {
            if (value.equals("Meeting Title") || value.equals("Meeting Title / Tiêu đề cuộc họp")) return "Subject";
            if (part.equals("detailsTitle") && (value.equals("Meeting") || value.equals("Meeting / Cuộc họp"))) return "Subject";
        }
        return value;
    }
    // Normalize only standard legacy date/time labels; leave custom wording and values alone.
    static String normalizeDateTimeLabel(String part, String value) {
        if (part.equals("dateLabel")) {
            if (value.equals("DATE")) return "Date";
            if (value.equals("DATE / NGÀY") || value.equals("Date / NGÀY") || value.equals("DATE / Ngày")) return "Date / Ngày";
        }
        if (part.equals("timeLabel")) {
            if (value.equals("TIME")) return "Time";
            if (value.equals("TIME / GIỜ") || value.equals("Time / GIỜ") || value.equals("TIME / Giờ")) return "Time / Giờ";
        }
        return value;
    }
    // Recognize only exact, well-known labels, including older customized templates.
    private static String legacyLabel(String part, String plain) {
        if (part.equals("detailsTitle") || part.equals("meetingTitleLabel")) {
            if (plain.equalsIgnoreCase("Subject") || plain.equalsIgnoreCase("Suject")) return "Chủ đề";
        }
        if (part.equals("locationLabel") && plain.equalsIgnoreCase("Factory")) return "Nhà máy";
        if (part.equals("dateLabel") && plain.equals("Date")) return "Ngày";
        if (part.equals("timeLabel") && plain.equals("Time")) return "Giờ";
        return null;
    }
    private static String factoryLocation(String plain) {
        // Only translate a standalone factory designation; leave arbitrary location names untouched.
        Matcher m=Pattern.compile("(?i)^Factory(?:\\s+([A-Z]|[0-9]+[A-Z]?))?$").matcher(plain);
        if (!m.matches()) return null;
        return "Nhà máy"+(m.group(1)==null?"":" "+m.group(1));
    }
    static BookingMailTemplates.Content render(BookingMailTemplates.Content source, Set<String> custom) {
        String html=source.html(),subject=source.subject();
        if (!custom.contains("subject")) {
            if(subject.equals("[Meeting Room] Test email")) subject += " / Email thử nghiệm";
            else for(var entry:SUBJECTS.entrySet()) if(subject.startsWith(entry.getKey())) {
                String prefix=entry.getKey(); subject=prefix.substring(0,prefix.length()-3)+" / "+entry.getValue()+" - "+subject.substring(prefix.length()); break;
            }
        }
        for(String part:PARTS) {
            if(part.equals("button") && custom.contains("buttonText")) continue;
            String start="<!--mail:"+part+"-->",end="<!--/mail:"+part+"-->";
            int at=html.indexOf(start); if(at<0) continue; int from=at+start.length(),to=html.indexOf(end,from); if(to<0) continue;
            String raw=html.substring(from,to),updated=raw;
            if(part.equals("button")) {
                if(custom.contains(part)) continue;
                for(String label:List.of("View Booking Details","View My Bookings","View My Booking","Review Booking","View Booking")) {
                    // Replace visible button text only, never href/URL or arbitrary user content.
                    if(raw.contains(">"+label+" &gt;") || raw.contains(">"+label+" &#8594;")) {
                        String text=label+" / "+TEXT.get(label);
                        updated=raw.replace(">"+label+" &gt;",">"+text+" &gt;").replace(">"+label+" &#8594;",">"+text+" &#8594;").replace("width:215px;","width:360px;"); break;
                    }
                }
            } else {
                String plain=HtmlUtils.htmlUnescape(raw.replaceAll("(?i)<br\\s*/?>"," ").replaceAll("(?s)<[^>]*>","")).trim();
                String normalized=normalizeDateTimeLabel(part,normalizeSubjectLabel(part,plain));
                if (!normalized.equals(plain)) {
                    raw=raw.replace(BookingMailTemplates.safe(plain),BookingMailTemplates.safe(normalized));
                    plain=normalized;
                    updated=raw;
                }
                String knownLabel=legacyLabel(part,plain);
                // Preserve arbitrary custom text, but localize the exact legacy labels above.
                if(custom.contains(part) && knownLabel==null) { html=html.substring(0,from)+updated+html.substring(to); continue; }
                String vi=knownLabel!=null?knownLabel:(part.equals("locationValue")?factoryLocation(plain):TEXT.get(plain));
                if(vi==null && part.equals("greeting") && plain.startsWith("Dear ") && plain.endsWith(",")) vi="Kính gửi "+plain.substring(5);
                if(vi!=null) {
                    String addition=(Set.of("intro","outro","footer","greeting").contains(part)?"<br>":" / ")+BookingMailTemplates.safe(vi);
                    // Insert before the first closing tag after the last visible character (inside the original styled element).
                    Matcher m=Pattern.compile("(?s)([^<>]+)(?=</[^>]+>(?:\\s*</[^>]+>)*\\s*$)").matcher(raw);
                    int pos=-1; while(m.find())pos=m.end();
                    if(pos<0 && !raw.contains("<"))pos=raw.length();
                    if(pos>=0) {
                        updated=raw.substring(0,pos)+addition+raw.substring(pos);
                        if(knownLabel!=null && plain.equalsIgnoreCase("Suject"))
                            updated=updated.replaceFirst("(?i)Suject(?= / )", "Subject");
                    }
                }
            }
            html=html.substring(0,from)+updated+html.substring(to);
        }
        return new BookingMailTemplates.Content(subject,html);
    }
}
