package learning.helpdesk;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import jakarta.validation.constraints.*;

/** Immutable records prevent one thread from observing a partly updated ticket. */
record Ticket(UUID id,String owner,String subject,String description,String status){}
record CreateTicket(@NotBlank @Size(max=120) String subject,@NotBlank @Size(max=2000) String description){}

@Service
class HelpdeskService {
    private final Map<UUID,Ticket> tickets = new ConcurrentHashMap<>();

    Ticket create(CreateTicket request, Authentication principal) {
        // The owner comes from the verified JWT subject, NOT a caller-supplied owner field.
        Ticket ticket=new Ticket(UUID.randomUUID(),principal.getName(),request.subject(),request.description(),"OPEN");
        tickets.put(ticket.id(),ticket);
        return ticket;
    }

    boolean agent(Authentication principal) {
        return principal.getAuthorities().stream().anyMatch(role -> role.getAuthority().equals("ROLE_AGENT"));
    }

    Ticket get(UUID id, Authentication principal) {
        // TODO: Find the ticket and enforce object ownership or agent authority.
        throw new UnsupportedOperationException("TODO implementation");
    }

    List<Ticket> list(Authentication principal) {
        return tickets.values().stream().filter(t->agent(principal)||t.owner().equals(principal.getName()))
            .sorted(Comparator.comparing(Ticket::id)).toList();
    }

    Ticket resolve(UUID id, Authentication principal) {
        // TODO: Require an agent and atomically transition OPEN to RESOLVED.
        throw new UnsupportedOperationException("TODO implementation");
    }
}
