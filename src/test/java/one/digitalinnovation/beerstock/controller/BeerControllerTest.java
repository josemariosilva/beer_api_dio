package one.digitalinnovation.beerstock.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import one.digitalinnovation.beerstock.dto.BeerDTO;
import one.digitalinnovation.beerstock.dto.QuantityDTO;
import one.digitalinnovation.beerstock.enums.BeerType;
import one.digitalinnovation.beerstock.exception.BeerAlreadyRegisteredException;
import one.digitalinnovation.beerstock.exception.BeerNotFoundException;
import one.digitalinnovation.beerstock.exception.BeerStockExceededException;
import one.digitalinnovation.beerstock.service.BeerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = BeerController.class)
class BeerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private BeerService beerService;

    @Autowired
    private ObjectMapper objectMapper;

    private BeerDTO createBeerDTO() {
        return BeerDTO.builder()
                .id(1L)
                .name("Heineken")
                .brand("Heineken")
                .max(50)
                .quantity(10)
                .type(BeerType.LAGER)
                .build();
    }

    @Test
    void whenPOSTIsCalledThenABeerIsCreated() throws Exception {
        BeerDTO dto = createBeerDTO();
        when(beerService.createBeer(any(BeerDTO.class))).thenReturn(dto);

        mockMvc.perform(post("/api/v1/beers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name", is(dto.getName())));
    }

    @Test
    void whenPOSTIsCalledWithInvalidDataThenReturnBadRequest() throws Exception {
        BeerDTO invalid = BeerDTO.builder().build(); // missing required fields

        mockMvc.perform(post("/api/v1/beers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void whenGETIsCalledWithValidNameThenOkStatusIsReturned() throws Exception {
        BeerDTO dto = createBeerDTO();
        when(beerService.findByName(dto.getName())).thenReturn(dto);

        mockMvc.perform(get("/api/v1/beers/{name}", dto.getName())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is(dto.getName())));
    }

    @Test
    void whenGETIsCalledWithNotRegisteredNameThenNotFoundIsReturned() throws Exception {
        when(beerService.findByName("x")).thenThrow(new BeerNotFoundException("x"));

        mockMvc.perform(get("/api/v1/beers/{name}", "x"))
                .andExpect(status().isNotFound());
    }

    @Test
    void whenGETListIsCalledThenReturnListOfBeers() throws Exception {
        BeerDTO dto = createBeerDTO();
        when(beerService.listAll()).thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/beers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is(dto.getName())));
    }

    @Test
    void whenDELETEIsCalledWithValidIdThenNoContentIsReturned() throws Exception {
        doNothing().when(beerService).deleteById(1L);

        mockMvc.perform(delete("/api/v1/beers/{id}", 1L))
                .andExpect(status().isNoContent());
    }

    @Test
    void whenPATCHIsCalledToIncrementThenReturnOk() throws Exception {
        BeerDTO dto = createBeerDTO();
        QuantityDTO qDto = new QuantityDTO();
        qDto.setQuantity(5);

        when(beerService.increment(eq(dto.getId()), anyInt())).thenReturn(dto);

        mockMvc.perform(patch("/api/v1/beers/{id}/increment", dto.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(qDto)))
                .andExpect(status().isOk());
    }
}
