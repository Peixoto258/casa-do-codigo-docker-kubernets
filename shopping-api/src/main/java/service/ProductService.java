package service;

import dto.ProductDTO;
import org.alvesneto.shoppingapi.exception.DependencyServiceException;
import org.alvesneto.shoppingapi.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Service
public class ProductService {
    private String productApiURL = "http://localhost:8081";

    public ProductDTO getProductByIdentifier(String productIdentifier) {
        try {
            WebClient webClient = WebClient.builder()
                    .baseUrl(productApiURL)
                    .build();
            Mono<ProductDTO> product = webClient.get()
                    .uri("/product/" + productIdentifier)
                    .retrieve()
                    .bodyToMono(ProductDTO.class);
            ProductDTO result = product.block();
            if (result == null) {
                throw new ResourceNotFoundException("Product not found.");
            }
            return result;
        } catch (WebClientResponseException exception) {
            if (exception.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
                throw new ResourceNotFoundException("Product not found.");
            }
            throw new DependencyServiceException("Product service is unavailable.", exception);
        } catch (WebClientRequestException exception) {
            throw new DependencyServiceException("Product service is unavailable.", exception);
        }
    }
}
