package com.transithub.operator.controller;

import com.transithub.operator.entity.TransportOperator;
import com.transithub.operator.repository.TransportOperatorRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/operators")
@Tag(name = "2. API Quản lý Nhà Xe & Đối Tác Vận Tải", description = "Các API truy vấn thông tin đối tác các hãng xe (Phương Trang FUTA, Thành Bưởi, Hoàng Long, Kumho Samco...)")
public class OperatorController {

    private final TransportOperatorRepository transportOperatorRepository;

    public OperatorController(TransportOperatorRepository transportOperatorRepository) {
        this.transportOperatorRepository = transportOperatorRepository;
    }

    @GetMapping
    @Operation(summary = "Lấy tất cả danh sách nhà xe đối tác", description = "Trả về danh sách các hãng xe khách liên tỉnh đang đối tác với hệ thống")
    public ResponseEntity<List<TransportOperator>> getAllOperators() {
        return ResponseEntity.ok(transportOperatorRepository.findAll());
    }
}
