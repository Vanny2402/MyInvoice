package com.example.invoicing;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.http.Cookie;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:invoicing-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"spring.datasource.driver-class-name=org.h2.Driver",
		"spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
		"spring.jpa.hibernate.ddl-auto=create-drop",
		"server.servlet.session.cookie.same-site=None",
		"app.auth.username=test-user",
		"app.auth.password=test-password",
		"app.cors.allowed-origins=http://localhost:5173,https://reactwebtest-s1rl.onrender.com",
		"telegram.bot.token=test-token"
})
@AutoConfigureMockMvc
class ProductApiSampleApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Test
	void contextLoads() {
	}

	@Test
	void corsAllowsNewRenderFrontendOrigin() throws Exception {
		mockMvc.perform(options("/api/auth/csrf")
				.header("Origin", "https://reactwebtest-s1rl.onrender.com")
				.header("Access-Control-Request-Method", "GET"))
				.andExpect(status().isOk())
				.andExpect(header().string(
						"Access-Control-Allow-Origin",
						"https://reactwebtest-s1rl.onrender.com"))
				.andExpect(header().string("Access-Control-Allow-Credentials", "true"));
	}

	@Test
	void loginCreatesSessionAndLogoutInvalidatesIt() throws Exception {
		MvcResult csrfResult = mockMvc.perform(get("/api/auth/csrf"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.token").isNotEmpty())
				.andReturn();

		MockHttpServletResponse csrfResponse = csrfResult.getResponse();
		Cookie csrfCookie = csrfResponse.getCookie("XSRF-TOKEN");
		assertNotNull(csrfCookie);
		assertEquals("None", csrfCookie.getAttribute("SameSite"));
		String csrfToken = objectMapper.readTree(csrfResponse.getContentAsString())
				.get("token")
				.asText();

		MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
				.cookie(csrfCookie)
				.header("X-XSRF-TOKEN", csrfToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"username\":\"test-user\",\"password\":\"test-password\"}"))
				.andExpect(status().isNoContent())
				.andReturn();

		MockHttpSession session = (MockHttpSession) loginResult.getRequest().getSession(false);
		assertNotNull(session);

		mockMvc.perform(get("/api/auth/session").session(session))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.username").value("test-user"));

		mockMvc.perform(get("/api/products"))
				.andExpect(status().isUnauthorized());

		mockMvc.perform(post("/api/auth/logout")
				.cookie(csrfCookie)
				.session(session)
				.header("X-XSRF-TOKEN", csrfToken))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/auth/session"))
				.andExpect(status().isUnauthorized());
	}
}
