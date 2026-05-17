package com.re.ss2b5;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/genie")
public class GenieController {

    private static int wishCount = 0;
    private static final int MAX_WISHES = 3;

    private List<String> wishHistory = new ArrayList<>();

    private void checkWishLimit() {
        if (wishCount >= MAX_WISHES) {
            wishHistory.add("Điều ước bị từ chối: Hết lượt ước");
            throw new WishLimitExceededException("Thần đèn đã hết lượt ước!");
        }
    }

    @PostMapping("/wish/item")
    public ResponseEntity<?> createMagicItem(@RequestBody WishRequest request) {

        checkWishLimit();

        if (request.getContent() == null || request.getContent().isEmpty()) {
            wishHistory.add("Điều ước thất bại: thiếu tên item");
            throw new InvalidWishException("Tên item không được để trống!");
        }

        wishCount++;

        String result = "Thần đèn đã tạo item: " + request.getContent();

        wishHistory.add(result);

        return new ResponseEntity<>(
                Map.of("message", result),
                HttpStatus.CREATED
        );
    }


    @PutMapping("/wish/status")
    public ResponseEntity<?> changeStatus(@RequestBody WishRequest request) {

        checkWishLimit();

        if (request.getContent() == null || request.getContent().isEmpty()) {
            wishHistory.add("Điều ước thất bại: thiếu trạng thái");
            throw new InvalidWishException("Trạng thái không hợp lệ!");
        }

        wishCount++;

        String result = "Trạng thái đã đổi thành: " + request.getContent();

        wishHistory.add(result);

        return ResponseEntity.ok(
                Map.of("message", result)
        );
    }

    @GetMapping("/wish/fact")
    public ResponseEntity<?> randomFact() {

        checkWishLimit();

        wishCount++;

        String fact = "Thần đèn nói: Kiến trúc REST phù hợp với Microservices!";

        wishHistory.add(fact);

        return ResponseEntity.ok(
                Map.of("message", fact)
        );
    }

    @GetMapping("/history")
    public ResponseEntity<List<String>> getHistory() {
        return ResponseEntity.ok(wishHistory);
    }

    @GetMapping("/remaining")
    public ResponseEntity<?> remainingWishes() {

        int remaining = MAX_WISHES - wishCount;

        return ResponseEntity.ok(
                Map.of("remainingWishes", remaining)
        );
    }
}
