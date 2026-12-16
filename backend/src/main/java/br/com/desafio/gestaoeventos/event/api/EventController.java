package br.com.desafio.gestaoeventos.event.api;

import br.com.desafio.gestaoeventos.event.api.dto.EventPageResponse;
import br.com.desafio.gestaoeventos.event.api.dto.EventResponse;
import br.com.desafio.gestaoeventos.event.api.dto.EventUpdateRequest;
import br.com.desafio.gestaoeventos.event.api.dto.EventWriteRequest;
import br.com.desafio.gestaoeventos.event.application.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Validated
@RestController
@RequestMapping("/api/events")
@Tag(name = "Eventos", description = "Ciclo de vida dos eventos")
public class EventController {

    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Lista eventos ativos, paginados pela data")
    @ApiResponse(responseCode = "200", description = "Página de eventos")
    @ApiResponse(responseCode = "400", description = "Paginação inválida")
    public EventPageResponse list(
            @Parameter(description = "Página, começando em 0")
            @RequestParam(defaultValue = PageLimits.DEFAULT_PAGE)
            @Min(value = 0, message = "A página começa em 0.")
            int page,
            @Parameter(description = "Quantidade de itens, de 1 a 100")
            @RequestParam(defaultValue = PageLimits.DEFAULT_SIZE)
            @Min(value = 1, message = "O tamanho da página deve ser pelo menos 1.")
            @Max(value = PageLimits.MAX_SIZE, message = "O tamanho da página não pode passar de 100.")
            int size) {
        return service.list(page, size);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um evento ativo pelo identificador")
    @ApiResponse(responseCode = "200", description = "Evento encontrado")
    @ApiResponse(responseCode = "404", description = "Evento inexistente ou já removido")
    public EventResponse findById(@PathVariable @Min(value = 1, message = "O identificador deve ser positivo.") Long id) {
        return service.findById(id);
    }

    @PostMapping
    @Operation(summary = "Cria um evento")
    @ApiResponse(responseCode = "201", description = "Evento criado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    public ResponseEntity<EventResponse> create(@Valid @RequestBody EventWriteRequest request) {
        EventResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Substitui os dados de um evento")
    @ApiResponse(responseCode = "200", description = "Evento atualizado")
    @ApiResponse(responseCode = "400", description = "Dados inválidos")
    @ApiResponse(responseCode = "404", description = "Evento inexistente ou já removido")
    @ApiResponse(responseCode = "409", description = "O evento foi alterado por outra operação")
    public EventResponse update(
            @PathVariable @Min(value = 1, message = "O identificador deve ser positivo.") Long id,
            @Valid @RequestBody EventUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remove o evento de forma lógica")
    @ApiResponse(responseCode = "204", description = "Evento marcado como removido")
    @ApiResponse(responseCode = "404", description = "Evento inexistente ou já removido")
    public ResponseEntity<Void> delete(@PathVariable @Min(value = 1, message = "O identificador deve ser positivo.") Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
