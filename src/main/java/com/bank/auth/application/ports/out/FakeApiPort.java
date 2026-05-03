package com.bank.auth.application.ports.out;

import com.bank.auth.infrastructure.output.fake_api.dto.ProductResponse;
import reactor.core.publisher.Flux;

public interface FakeApiPort {
    Flux<ProductResponse> getProducts();
}
