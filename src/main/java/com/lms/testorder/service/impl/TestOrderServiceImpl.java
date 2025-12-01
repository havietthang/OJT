package com.lms.testorder.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lms.testorder.config.CurrentUser;
import com.lms.testorder.dto.*;
import com.lms.testorder.entity.*;
import com.lms.testorder.repository.*;
import com.lms.testorder.service.TestOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.Period;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import org.springframework.web.client.RestTemplate;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@Transactional
public class TestOrderServiceImpl implements TestOrderService {

    private final TestOrderRepository testOrderRepository;
    private final PatientRepository patientRepository;
    private final PatientMedicalRecordRepository recordRepository;
    private final TestOrderItemRepository testOrderItemRepository;
    private final TestTypeRepository testTypeRepository;
    private final ObjectMapper mapper = new ObjectMapper();
    private final RestTemplate restTemplate = new RestTemplate();
    private String generateNextItemId() {

        String maxId = testOrderItemRepository.findMaxId();  // ví dụ "TOI015"

        if (maxId == null) {
            return "TOI001";
        }

        int num = Integer.parseInt(maxId.replace("TOI", ""));
        num++; // Tăng lên 1

        return String.format("TOI%03d", num);
    }

    // -------------------------
    // 🔹 GET ALL ORDERS
    // -------------------------
    @Override
    public List<TestOrderResponse> getAllOrders() {
        return testOrderRepository.findAll()
                .stream()
                .filter(o -> !Boolean.TRUE.equals(o.getIsDeleted()))
                .map(order -> {

                    TestOrderResponse response = mapToResponse(order);

                    // Ẩn items khi list
                    response.setItems(null);

                    // Lấy danh sách test type id
                    List<String> testTypes = testOrderItemRepository
                            .findByTestOrder_TestOrderId(order.getTestOrderId())
                            .stream()
                            .map(TestOrderItem::getTestTypeId)
                            .collect(Collectors.toList());

                    response.setTestTypes(testTypes);

                    return response;
                })
                .collect(Collectors.toList());
    }

    // -------------------------
    // 🔹 GET ORDERS BY MEDICAL RECORD ID
    // -------------------------
    @Override
    public List<TestOrderResponse> getOrdersByMedicalRecordId(String recordId) {
        return testOrderRepository.findAll()
                .stream()
                .filter(order -> !Boolean.TRUE.equals(order.getIsDeleted()))
                .filter(order -> recordId.equals(order.getPatientMedicalRecordId()))
                .map(order -> {

                    TestOrderResponse response = mapToResponse(order);
                    response.setItems(null);

                    List<String> testTypes = testOrderItemRepository
                            .findByTestOrder_TestOrderId(order.getTestOrderId())
                            .stream()
                            .map(TestOrderItem::getTestTypeId)
                            .collect(Collectors.toList());

                    response.setTestTypes(testTypes);

                    return response;
                })
                .collect(Collectors.toList());
    }

    // -------------------------
    // 🔹 GET ORDERS BY MEDICAL RECORD ID (PAGED)
    // -------------------------
    @Override
    public PageResponse<TestOrderResponse> getOrdersByMedicalRecordIdPaged(String recordId, int page, int size) {
        List<TestOrder> allOrders = testOrderRepository.findAll()
                .stream()
                .filter(order -> !Boolean.TRUE.equals(order.getIsDeleted()))
                .filter(order -> recordId.equals(order.getPatientMedicalRecordId()))
                .collect(Collectors.toList());

        int totalElements = allOrders.size();
        int totalPages = (int) Math.ceil((double) totalElements / size);
        int start = page * size;

        List<TestOrderResponse> content = allOrders.stream()
                .skip(start)
                .limit(size)
                .map(order -> {
                    TestOrderResponse response = mapToResponse(order);
                    response.setItems(null);

                    List<String> testTypes = testOrderItemRepository
                            .findByTestOrder_TestOrderId(order.getTestOrderId())
                            .stream()
                            .map(TestOrderItem::getTestTypeId)
                            .collect(Collectors.toList());

                    response.setTestTypes(testTypes);

                    return response;
                })
                .collect(Collectors.toList());

        return PageResponse.<TestOrderResponse>builder()
                .content(content)
                .page(page)
                .size(size)
                .totalElements(totalElements)
                .totalPages(totalPages)
                .first(page == 0)
                .last(page >= totalPages - 1)
                .build();
    }


    // -------------------------
    // 🔹 GET ORDER BY ID
    // -------------------------
    @Override
    public TestOrderResponse getOrderById(String id) {
        TestOrder order = testOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test Order not found"));

        return mapToResponse(order);
    }

    // -------------------------
    // 🔹 CREATE ORDER
    // -------------------------
    @Override
    public TestOrderResponse createOrder(TestOrderCreateRequest request) {

        PatientMedicalRecord record = recordRepository.findById(request.getPatientMedicalRecordId())
                .orElseThrow(() -> new RuntimeException("Patient Medical Record not found"));

        Patient patient = record.getPatient();

        int age = 0;
        if (patient.getDateOfBirth() != null) {
            age = Period.between(patient.getDateOfBirth(), java.time.LocalDate.now()).getYears();
        }

        long count = testOrderRepository.count() + 1;
        String nextId = String.format("TO%03d", count);

        TestOrder order = TestOrder.builder()
                .testOrderId(nextId)
                .patientId(patient.getPatientId())
                .patientMedicalRecordId(record.getPatientMedicalRecordId())
                .orderNumber("ORD-" + System.currentTimeMillis())
                .patientName(patient.getFullName())
                .age(age)
                .gender(patient.getGender().toString())
                .phoneNumber(patient.getPhoneNumber())
                .email(patient.getEmail())
                .address(patient.getAddress())
                .dateOfBirth(patient.getDateOfBirth())
                .status("PENDING")
                .priority(request.getPriority() != null ? request.getPriority() : "NORMAL")
                .clinicalNotes(request.getClinicalNotes())
                .isDeleted(false)
                .createdAt(OffsetDateTime.now())
                .updatedAt(OffsetDateTime.now())
                .createdBy(CurrentUser.userId())
                .updatedBy(CurrentUser.userId())
                .build();

        testOrderRepository.save(order);

        if (request.getItems() != null && !request.getItems().isEmpty()) {

            AtomicLong itemCounter = new AtomicLong(testOrderItemRepository.count());

            List<TestOrderItem> items = request.getItems().stream()
                    .map(itemReq -> {

                        String nextItemId = String.format("TOI%03d", itemCounter.incrementAndGet());

                        return TestOrderItem.builder()
                                .testOrderItemId(nextItemId)
                                .testTypeId(itemReq.getTestTypeId())
                                .status(itemReq.getStatus() != null ? itemReq.getStatus() : "PENDING")
                                .specialInstructions(itemReq.getSpecialInstructions())
                                .createdAt(OffsetDateTime.now())
                                .testOrder(order)
                                .build();
                    })
                    .collect(Collectors.toList());

            order.setTestOrderItems(items);
            testOrderItemRepository.saveAll(items);
        }

        return mapToResponse(order);
    }

    // -------------------------
    // 🔹 UPDATE ORDER
    // -------------------------
    @Override
    @Transactional
    public TestOrderResponse updateOrder(String id, TestOrderUpdateRequest request) {

        TestOrder order = testOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test Order not found"));

        // --- Update thông tin cơ bản ---
        if (request.getStatus() != null) order.setStatus(request.getStatus());
        if (request.getPriority() != null) order.setPriority(request.getPriority());
        if (request.getClinicalNotes() != null) order.setClinicalNotes(request.getClinicalNotes());

        // --- Update Test Types ---
        if (request.getTestTypes() != null) {

            // 1) Clear collection cũ (KHÔNG replace list)
            if (order.getTestOrderItems() == null) {
                order.setTestOrderItems(new ArrayList<>());
            } else {
                order.getTestOrderItems().clear(); // Hibernate tự delete orphan
            }

            // 2) Add list items mới
            for (String typeId : request.getTestTypes()) {

                TestOrderItem item = TestOrderItem.builder()
                        .testOrderItemId(generateNextItemId())  // <-- ID tăng dần đẹp
                        .testTypeId(typeId)
                        .status("PENDING")
                        .testOrder(order)
                        .createdAt(OffsetDateTime.now())
                        .build();

                order.getTestOrderItems().add(item);
            }
        }

        order.setUpdatedAt(OffsetDateTime.now());
        testOrderRepository.save(order);

        return mapToResponse(order);
    }


    // -------------------------
    // 🔹 DELETE ORDER
    // -------------------------
    @Override
    public void deleteOrder(String id) {
        TestOrder order = testOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Test Order not found"));

        order.setIsDeleted(true);
        order.setUpdatedAt(OffsetDateTime.now());

        testOrderRepository.save(order);
    }

    // ==============================================================
    // ⭐ CHUYỂN ENTITY → RESPONSE (Full Details)
    // ==============================================================
    private TestOrderResponse mapToResponse(TestOrder entity) {
        String creatorName = getUserFullName(entity.getCreatedBy());
        return TestOrderResponse.builder()
                .testOrderId(entity.getTestOrderId())
                .orderNumber(entity.getOrderNumber())
                .patientName(entity.getPatientName())
                .status(entity.getStatus())
                .priority(entity.getPriority())
                .clinicalNotes(entity.getClinicalNotes())
                .createdBy(entity.getCreatedBy())       // 👈 THÊM
                .createdAt(entity.getCreatedAt())       // 👈 THÊM
                .createdByName(creatorName)
                .items(
                        entity.getTestOrderItems() == null ? null :
                                entity.getTestOrderItems().stream()
                                        .map(this::mapItem)
                                        .toList()
                )
                .build();
    }
    private String getUserFullName(String userId) {
        try {
            String url = "http://localhost:8081/api/internal/users/" + userId;
            var response = restTemplate.getForObject(url, java.util.Map.class);

            if (response != null && response.get("fullName") != null) {
                return response.get("fullName").toString();
            }
        } catch (Exception e) {
            System.out.println("⚠ Cannot fetch user full name for id = " + userId);
        }
        return null;
    }

    // ==============================================================
    // ⭐ MAP ITEM + LẤY TÊN TEST TYPE TỪ DB
    // ==============================================================
    private TestOrderItemResponse mapItem(TestOrderItem item) {

        String testTypeName = testTypeRepository.findById(item.getTestTypeId())
                .map(TestType::getTestTypeName)
                .orElse("Unknown Test Type");

        return TestOrderItemResponse.builder()
                .testOrderItemId(item.getTestOrderItemId())
                .testTypeId(item.getTestTypeId())
                .testTypeName(testTypeName)
                .status(item.getStatus())
                .specialInstructions(item.getSpecialInstructions())
                .build();
    }
}
