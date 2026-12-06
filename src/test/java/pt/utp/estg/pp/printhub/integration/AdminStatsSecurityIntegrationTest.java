package pt.utp.estg.pp.printhub.integration;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pt.utp.estg.pp.printhub.config.SecurityConfig;
import pt.utp.estg.pp.printhub.controller.AdminStatsController;
import pt.utp.estg.pp.printhub.exception.SecurityErrorHandler;
import pt.utp.estg.pp.printhub.repository.UserRepository;
import pt.utp.estg.pp.printhub.service.StatsService;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminStatsController.class)
@EnableWebSecurity
@Import({
        SecurityConfig.class,
        SecurityErrorHandler.class
})
@TestPropertySource(properties = {
        "app.cors.allowed-origins=http://localhost:5173",
        "app.jwt.secret=chave-exclusiva-para-testes-com-mais-de-32-caracteres"
})
class AdminStatsSecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StatsService statsService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @MockitoBean
    private UserRepository userRepository;

    @ParameterizedTest
    @ValueSource(strings = {
            "/admin/stats/sales-by-month",
            "/admin/stats/orders-by-status",
            "/admin/stats/top-materials"
    })
    void deveBloquearEstatisticasSemAutenticacao(String url) throws Exception {
        mockMvc.perform(get(url))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/admin/stats/sales-by-month",
            "/admin/stats/orders-by-status",
            "/admin/stats/top-materials"
    })
    void deveBloquearEstatisticasParaCliente(String url) throws Exception {
        mockMvc.perform(get(url)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_CUSTOMER"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/admin/stats/sales-by-month",
            "/admin/stats/orders-by-status",
            "/admin/stats/top-materials"
    })
    void devePermitirEstatisticasParaAdministrador(String url) throws Exception {
        mockMvc.perform(get(url)
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }
}
