package com.gnews.fake.controller;

import com.gnews.fake.domain.Article;
import com.gnews.fake.domain.Source;
import com.gnews.fake.repository.ArticleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ArticleApiTest {

    private static final String API_KEY = "test-api-key";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ArticleRepository articleRepository;

    @BeforeEach
    void setUp() {
        when(articleRepository.findAll()).thenReturn(List.of(
                article("tech-pt-br-new", "Tecnologia Nebulosa", "Atualização do setor",
                        "technology", "pt", "br", "2025-01-04T10:00:00"),
                article("tech-pt-br-old", "Tecnologia Alpha", "Outro assunto",
                        "technology", "pt", "br", "2025-01-03T10:00:00"),
                article("tech-en-us", "Technology Nebula", "English article",
                        "technology", "en", "us", "2025-01-06T10:00:00"),
                article("business-pt-br", "Negócios", "Relatório sobre nebulosa",
                        "business", "pt", "br", "2025-01-05T10:00:00"),
                article("tech-pt-us", "Tecnologia dos EUA", "País diferente",
                        "technology", "pt", "us", "2025-01-07T10:00:00"),
                article("health-en-us", "Health", "Different category",
                        "health", "en", "us", "2025-01-08T10:00:00")));
    }

    @Test
    void topHeadlinesReturnsExpectedHomeArticlesAndExcludesNonmatchingFilters() throws Exception {
        mockMvc.perform(get("/api/v4/top-headlines")
                        .param("category", "technology")
                        .param("lang", "pt")
                        .param("country", "br")
                        .param("max", "10")
                        .param("apikey", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalArticles").value(2))
                .andExpect(jsonPath("$.articles.length()").value(2))
                .andExpect(jsonPath("$.articles[0].id").value("tech-pt-br-new"))
                .andExpect(jsonPath("$.articles[1].id").value("tech-pt-br-old"));
    }

    @Test
    void topHeadlinesRespectsMaxWhileKeepingFilteredTotal() throws Exception {
        mockMvc.perform(get("/api/v4/top-headlines")
                        .param("category", "technology")
                        .param("lang", "pt")
                        .param("country", "br")
                        .param("max", "1")
                        .param("apikey", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalArticles").value(2))
                .andExpect(jsonPath("$.articles.length()").value(1))
                .andExpect(jsonPath("$.articles[0].id").value("tech-pt-br-new"));
    }

    @Test
    void searchReturnsOnlyArticlesMatchingTitleOrDescription() throws Exception {
        mockMvc.perform(get("/api/v4/search")
                        .param("q", "nebulosa")
                        .param("apikey", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalArticles").value(2))
                .andExpect(jsonPath("$.articles.length()").value(2))
                .andExpect(jsonPath("$.articles[0].id").value("business-pt-br"))
                .andExpect(jsonPath("$.articles[1].id").value("tech-pt-br-new"));
    }

    @Test
    void topHeadlinesFiltersByCategory() throws Exception {
        mockMvc.perform(get("/api/v4/top-headlines")
                        .param("category", "technology")
                        .param("apikey", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalArticles").value(4))
                .andExpect(jsonPath("$.articles.length()").value(4))
                .andExpect(jsonPath("$.articles[0].id").value("tech-pt-us"))
                .andExpect(jsonPath("$.articles[1].id").value("tech-en-us"))
                .andExpect(jsonPath("$.articles[2].id").value("tech-pt-br-new"))
                .andExpect(jsonPath("$.articles[3].id").value("tech-pt-br-old"));
    }

    @Test
    void topHeadlinesFiltersBySelectedLanguageAndCountry() throws Exception {
        mockMvc.perform(get("/api/v4/top-headlines")
                        .param("lang", "pt")
                        .param("country", "br")
                        .param("apikey", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalArticles").value(3))
                .andExpect(jsonPath("$.articles[*].lang").value(
                        org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("pt"))))
                .andExpect(jsonPath("$.articles[*].source.country").value(
                        org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("br"))));

        mockMvc.perform(get("/api/v4/top-headlines")
                        .param("lang", "en")
                        .param("country", "us")
                        .param("apikey", API_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalArticles").value(2))
                .andExpect(jsonPath("$.articles[*].lang").value(
                        org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("en"))))
                .andExpect(jsonPath("$.articles[*].source.country").value(
                        org.hamcrest.Matchers.everyItem(org.hamcrest.Matchers.is("us"))));
    }

    @Test
    void acceptsConfiguredDemoApiKey() throws Exception {
        mockMvc.perform(get("/api/v4/top-headlines").param("apikey", API_KEY))
                .andExpect(status().isOk());
    }

    @Test
    void rejectsMissingOrIncorrectApiKey() throws Exception {
        mockMvc.perform(get("/api/v4/top-headlines"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v4/top-headlines").param("apikey", "incorrect"))
                .andExpect(status().isUnauthorized());
    }

    private static Article article(String id, String title, String description, String category,
            String lang, String country, String publishedAt) {
        return new Article(
                id,
                title,
                description,
                "Conteúdo de teste",
                "https://news.example.com/articles/" + id,
                "https://images.example.com/" + id + ".jpg",
                LocalDateTime.parse(publishedAt),
                lang,
                category,
                new Source("source-" + country, "Fonte " + country, "https://source.example.com", country));
    }
}
