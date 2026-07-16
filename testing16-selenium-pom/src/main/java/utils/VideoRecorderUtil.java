package utils;

import org.monte.media.Format;
import org.monte.media.math.Rational;
import org.monte.screenrecorder.ScreenRecorder;

import java.awt.AWTException;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.monte.media.FormatKeys.EncodingKey;
import static org.monte.media.FormatKeys.FrameRateKey;
import static org.monte.media.FormatKeys.KeyFrameIntervalKey;
import static org.monte.media.FormatKeys.MediaTypeKey;
import static org.monte.media.FormatKeys.MimeTypeKey;
import static org.monte.media.FormatKeys.MediaType;
import static org.monte.media.VideoFormatKeys.CompressorNameKey;
import static org.monte.media.VideoFormatKeys.DepthKey;
import static org.monte.media.VideoFormatKeys.ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE;
import static org.monte.media.VideoFormatKeys.QualityKey;

//    Quay video màn hình cho từng test case, CHỈ GIỮ LẠI video của test case FAIL.
//    Test case PASS thì video quay xong sẽ bị xoá luôn để đỡ tốn dung lượng.
//
//    Lưu ý quan trọng: class này CHỈ hoạt động khi máy có màn hình thật (local, headless=false).
//    Trên CI (GitHub Actions) luôn chạy với -Dheadless=true -> GraphicsEnvironment.isHeadless()
//    trả về true -> start()/stop() sẽ return ngay, không làm gì cả, không ném exception.
//    Vì vậy tính năng này không ảnh hưởng gì tới flow/tốc độ của CI.
//
//    Lưu ý: dùng biến static thường (không phải ThreadLocal) nên chỉ quay đúng khi chạy
//    tuần tự (1 test tại 1 thời điểm). Nếu chạy song song nhiều thread thì các recorder
//    sẽ ghi đè lẫn nhau -> chỉ nên bật video khi chạy testng.xml không parallel.
public class VideoRecorderUtil {

    private static ScreenRecorder recorder;

    public static void start(String testFolderPath) {
//        không có màn hình thật (CI) thì bỏ qua, không quay video
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }

        try {
            File videoFolder = new File(testFolderPath, "video");
            Files.createDirectories(Paths.get(videoFolder.getPath()));

            GraphicsConfiguration gc = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice()
                    .getDefaultConfiguration();

//            định dạng CHUNG CHO CẢ FILE xuất ra (không phải riêng track video/audio)
            Format fileFormat = new Format(
//                    MediaTypeKey = FILE: khai báo đây là định dạng của 1 file hoàn chỉnh
                    MediaTypeKey, MediaType.FILE,
//                    MimeTypeKey: kiểu container chứa video -> "video/avi" = đóng gói dạng .avi
                    MimeTypeKey, "video/avi"
            );

//            định dạng riêng cho TRACK VIDEO bên trong file .avi ở trên
            Format screenFormat = new Format(
//                    MediaTypeKey = VIDEO: khai báo track này là hình ảnh (khác với track âm thanh)
                    MediaTypeKey, MediaType.VIDEO,
//                    EncodingKey: thuật toán encode khung hình; TechSmith Screen Capture (TSCC)
//                    là codec chuyên quay màn hình, nén tốt cho ảnh có nhiều vùng màu đồng nhất
                    EncodingKey, ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE,
//                    CompressorNameKey: tên bộ nén sẽ ghi vào file .avi, phải khớp với EncodingKey
                    CompressorNameKey, ENCODING_AVI_TECHSMITH_SCREEN_CAPTURE,
//                    DepthKey: độ sâu màu (bit/pixel) -> 24 = màu thật (24-bit true color)
                    DepthKey, 24,
//                    FrameRateKey: tốc độ khung hình -> 15 khung hình/giây, đủ mượt để xem lại
//                    lỗi mà không tốn quá nhiều CPU/dung lượng như 30-60 fps
                    FrameRateKey, Rational.valueOf(15),
//                    QualityKey: chất lượng nén, từ 0.0 (nén nhiều, ảnh xấu) đến 1.0 (nén ít, ảnh nét)
                    QualityKey, 1.0f,
//                    KeyFrameIntervalKey: cứ sau bao nhiêu khung hình thì chèn 1 "keyframe" (khung
//                    hình đầy đủ, không phụ thuộc khung trước) -> 15*60 = 1 keyframe mỗi 60 giây
//                    (vì đang quay 15 fps), giúp file nhẹ hơn nhưng vẫn tua video được
                    KeyFrameIntervalKey, 15 * 60
            );

            recorder = new ScreenRecorder(
                    gc, // GraphicsConfiguration: màn hình nào sẽ được quay (lấy màn hình chính)
                    gc.getBounds(), // vùng quay: toàn bộ màn hình (bounds của gc)
                    fileFormat, // định dạng file .avi khai báo ở trên
                    screenFormat, // định dạng track video khai báo ở trên
                    null, // định dạng track riêng cho con trỏ chuột -> không dùng, để null
                    null, // định dạng track âm thanh -> không quay âm thanh, để null
                    videoFolder // thư mục lưu file video xuất ra
            );
            recorder.start();
        } catch (IOException | AWTException e) {
//            máy dev không hỗ trợ quay màn hình (VD: không có card màn hình ảo) ->
//            bỏ qua, không làm fail test case vì lỗi quay video
            System.out.println("Video recording could not start: " + e.getMessage());
        }
    }

//    dừng quay video; nếu test case FAIL thì giữ lại file, PASS thì xoá đi
    public static void stop(boolean testFailed) {
        if (recorder == null) {
            return;
        }

        try {
            recorder.stop();

            if (!testFailed) {
                recorder.getCreatedMovieFiles().forEach(File::delete);
            }
        } catch (IOException e) {
            System.out.println("Error stopping video recorder: " + e.getMessage());
        } finally {
            recorder = null;
        }
    }
}
