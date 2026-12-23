package learning.helpdesk;
import java.util.*;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

/** HTTP adapters validate request bodies, then delegate all business rules. */
@RestController
@RequestMapping("/tickets")
class HelpdeskController {
    private final HelpdeskService service;
    HelpdeskController(HelpdeskService service){this.service=service;}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    Ticket create(@Valid @RequestBody CreateTicket request,Authentication principal){return service.create(request,principal);}
    @GetMapping List<Ticket> list(Authentication principal){return service.list(principal);}
    @GetMapping("/{id}") Ticket get(@PathVariable UUID id,Authentication principal){return service.get(id,principal);}
    @PostMapping("/{id}/resolve") Ticket resolve(@PathVariable UUID id,Authentication principal){return service.resolve(id,principal);}
}
