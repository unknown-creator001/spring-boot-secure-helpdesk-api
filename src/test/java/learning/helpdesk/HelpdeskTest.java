package learning.helpdesk;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import tools.jackson.databind.json.JsonMapper;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest @AutoConfigureMockMvc
class HelpdeskTest {
    @Autowired MockMvc mvc;
    @MockitoBean JwtDecoder decoder;
    private static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor as(String subject,String role){
        return jwt().jwt(j->j.subject(subject)).authorities(new SimpleGrantedAuthority("ROLE_"+role));
    }
    @Test void unauthenticatedIs401() throws Exception {
        mvc.perform(get("/tickets")).andExpect(status().isUnauthorized());
    }
    @Test void roleAndOwnershipBoundaries() throws Exception {
        String json=mvc.perform(post("/tickets").with(as("alice","CUSTOMER")).contentType("application/json")
            .content("{\"subject\":\"Laptop\",\"description\":\"Cannot log in\"}"))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.owner").value("alice")).andReturn().getResponse().getContentAsString();
        String id=JsonMapper.builder().build().readTree(json).get("id").asText();
        mvc.perform(get("/tickets/"+id).with(as("bob","CUSTOMER"))).andExpect(status().isForbidden());
        mvc.perform(get("/tickets").with(as("bob","CUSTOMER"))).andExpect(jsonPath("$").isEmpty());
        mvc.perform(post("/tickets/"+id+"/resolve").with(as("alice","CUSTOMER"))).andExpect(status().isForbidden());
        mvc.perform(post("/tickets/"+id+"/resolve").with(as("agent","AGENT"))).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("RESOLVED"));
        mvc.perform(get("/tickets/"+id).with(as("alice","CUSTOMER"))).andExpect(status().isOk());
    }
    @Test void validatesInput() throws Exception {
        mvc.perform(post("/tickets").with(as("alice","CUSTOMER")).contentType("application/json").content("{}"))
            .andExpect(status().isBadRequest());
    }
    @Test void unknownRoleIsDenied() throws Exception {
        mvc.perform(get("/tickets").with(as("other","ADMIN"))).andExpect(status().isForbidden());
    }
    @Test void roleClaimMappingRejectsUnexpectedRoles() {
        var token=org.springframework.security.oauth2.jwt.Jwt.withTokenValue("test").header("alg","none").subject("alice")
            .claim("realm_access",java.util.Map.of("roles",java.util.List.of("CUSTOMER","ADMIN"))).build();
        assertEquals("ROLE_CUSTOMER",new SecurityConfig().roles(token).iterator().next().getAuthority());
        assertEquals(1,new SecurityConfig().roles(token).size());
    }
}
