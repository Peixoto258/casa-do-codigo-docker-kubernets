package service;

import dto.UserDTO;
import org.alvesneto.shoppingapi.exception.DependencyServiceException;
import org.alvesneto.shoppingapi.exception.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Service
public class UserService {
    private String userApiURL = "http://localhost:8080";

    public UserDTO getUserByCpf(String cpf) {
        try {
            WebClient webClient = WebClient.builder()
                    .baseUrl(userApiURL)
                    .build();
            Mono<UserDTO> user = webClient.get()
                    .uri("/user/" + cpf + "/cpf")
                    .retrieve()
                    .bodyToMono(UserDTO.class);
            UserDTO result = user.block();
            if (result == null) {
                throw new ResourceNotFoundException("User not found.");
            }
            return result;
        } catch (WebClientResponseException exception) {
            if (exception.getStatusCode().value() == HttpStatus.NOT_FOUND.value()) {
                throw new ResourceNotFoundException("User not found.");
            }
            throw new DependencyServiceException("User service is unavailable.", exception);
        } catch (WebClientRequestException exception) {
            throw new DependencyServiceException("User service is unavailable.", exception);
        }

    }
}
