package com.transithub.ingestion.mock;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/v1/mock/provider-b")
@Tag(name = "6. API Giả Lập Nguồn - Provider B (HTML Web Scraper Target)", description = "Endpoint giả lập trang Web HTML chứa lịch trình xe để thử nghiệm Web Scraper")
public class MockProviderBController {

    @GetMapping(value = "/trips-page", produces = MediaType.TEXT_HTML_VALUE)
    @Operation(summary = "Lấy trang Web HTML chứa lịch trình xe", description = "Trả về mã HTML trang Web chứa bảng danh sách chuyến xe đối tác B")
    public ResponseEntity<String> getTripsHtml() {
        LocalDateTime tomorrow = LocalDateTime.now().plusDays(1).withHour(8).withMinute(0).withSecond(0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

        String html = """
                <!DOCTYPE html>
                <html>
                <head><title>Provider B Schedule</title></head>
                <body>
                    <h2>Danh sách chuyến xe Provider B</h2>
                    <table id="schedule-table">
                        <thead>
                            <tr>
                                <th>Mã chuyến</th>
                                <th>Nhà xe</th>
                                <th>Điểm đi</th>
                                <th>Điểm đến</th>
                                <th>Khởi hành</th>
                                <th>Đến nơi</th>
                                <th>Giá vé</th>
                                <th>Loại xe</th>
                                <th>Số ghế</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr class="trip-row">
                                <td class="trip-id">PB-SGN-VTU-001</td>
                                <td class="operator">KUMHO_SAMCO</td>
                                <td class="origin">HCMC</td>
                                <td class="destination">Vũng Tàu</td>
                                <td class="departure">%s</td>
                                <td class="arrival">%s</td>
                                <td class="price">190000</td>
                                <td class="vehicle">Limousine 9 chỗ</td>
                                <td class="seats">9</td>
                            </tr>
                            <tr class="trip-row">
                                <td class="trip-id">PB-SGN-DLT-001</td>
                                <td class="operator">FUTA</td>
                                <td class="origin">Sài Gòn</td>
                                <td class="destination">Đà Lạt</td>
                                <td class="departure">%s</td>
                                <td class="arrival">%s</td>
                                <td class="price">290000</td>
                                <td class="vehicle">Giường nằm</td>
                                <td class="seats">34</td>
                            </tr>
                            <tr class="trip-row">
                                <td class="trip-id">PB-HAN-HLG-001</td>
                                <td class="operator">HOANG_LONG</td>
                                <td class="origin">Hà Nội</td>
                                <td class="destination">Bãi Cháy</td>
                                <td class="departure">%s</td>
                                <td class="arrival">%s</td>
                                <td class="price">220000</td>
                                <td class="vehicle">VIP Limousine</td>
                                <td class="seats">11</td>
                            </tr>
                        </tbody>
                    </table>
                </body>
                </html>
                """.formatted(
                tomorrow.format(formatter),
                tomorrow.plusHours(2).withMinute(30).format(formatter),
                tomorrow.format(formatter),
                tomorrow.plusHours(6).format(formatter),
                tomorrow.withHour(13).format(formatter),
                tomorrow.withHour(16).format(formatter)
        );

        return ResponseEntity.ok(html);
    }
}
