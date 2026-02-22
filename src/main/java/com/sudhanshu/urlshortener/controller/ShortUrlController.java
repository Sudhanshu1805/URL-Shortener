package com.sudhanshu.urlshortener.controller;
import com.sudhanshu.urlshortener.dto.CreateShortUrlRequest;
import com.sudhanshu.urlshortener.dto.ShortUrlResponse;
import com.sudhanshu.urlshortener.dto.ShortUrlStatsResponse;
import com.sudhanshu.urlshortener.dto.UpdateShortUrlRequest;
import com.sudhanshu.urlshortener.service.ShortUrlService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class ShortUrlController {
    private final ShortUrlService service;
    public ShortUrlController(ShortUrlService service){
        this.service = service;
    }

    @PostMapping("/shorten")
    public ResponseEntity<ShortUrlResponse> create(@Valid @RequestBody CreateShortUrlRequest req){
        var response = service.createOrReuse(req.url());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/shorten/{code}")
    public ResponseEntity<ShortUrlResponse> get(@PathVariable String code){
        return ResponseEntity.ok(service.getByCode(code));
    }

    @PutMapping("/shorten/{code}")
    public ResponseEntity<ShortUrlResponse> update(@PathVariable String code, @Valid @RequestBody UpdateShortUrlRequest req){
        return ResponseEntity.ok(service.update(code,req.url()));
    }

    @DeleteMapping("/shorten/{code}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String code){
        service.delete(code);
    }

    @GetMapping("/shorten/{code}/stats")
    public ResponseEntity<ShortUrlStatsResponse> stats(@PathVariable String code) {
        return ResponseEntity.ok(service.stats(code));
    }

    // Redirect endpoint (increments counter)
    @GetMapping("/r/{code}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        String target = service.resolveForRedirect(code);
        return ResponseEntity.status(HttpStatus.TEMPORARY_REDIRECT)
                .header("Location", target)
                .build();
    }
}

